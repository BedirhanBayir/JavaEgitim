# Day 29 – Final Projesi: Ürün & Kategori Yönetim API

29 günde öğrendiklerimi tek bir projede birleştirdim: MySQL'e bağlı, katmanlı mimarili (Controller → Service → Repository), DTO'lu, validasyonlu, global hata yönetimli bir REST API. Ürünler ve kategoriler arasında `@OneToMany` / `@ManyToOne` ilişkisi var.

```
Day29/
├── finalprojesi/                ← Spring Boot projesi
├── postman_collection.json      ← 28 istek, hepsi beklenen durum kodunu otomatik test ediyor
└── README.md
```

```
src/main/java/com/egitim/finalprojesi/
├── model/        Category, Product                          (entity'ler)
├── dto/          CategoryRequest, ProductRequest            (istek)
│                 CategoryResponse, CategoryDetailResponse,
│                 ProductResponse                            (cevap)
│                 ErrorResponse                              (hata cevabı)
├── repository/   CategoryRepository, ProductRepository
├── service/      CategoryService, ProductService
├── controller/   CategoryController, ProductController
├── exception/    ResourceNotFoundException, ResourceConflictException, GlobalExceptionHandler
├── config/       DataLoader                                 (örnek veri)
└── FinalProjeApplication.java
```

## Çalıştırma

1. **MySQL'i aç** ve `finalprojedb` veritabanını oluştur:
   - MySQL kuruluysa Workbench'te `CREATE DATABASE finalprojedb;`
   - ya da Docker ile: `finalprojesi` klasöründe `.env.example`'ı `.env` olarak kopyala, şifreyi yaz, `docker compose up -d`. (Day 27–28'deki `egitim-mysql` container açıksa önce `docker stop egitim-mysql`, ikisi de 3306 portunu kullanıyor.)
2. **Şifreyi ver:** IntelliJ → Run → Edit Configurations → `FinalProjeApplication` → Environment variables → `DB_PASSWORD=şifren` (kullanıcı `root` değilse `DB_USERNAME=...` da).
3. **Başlat:** `FinalProjeApplication`'ı çalıştır. Hibernate tabloları oluşturuyor, `DataLoader` 3 kategori ve 5 ürün ekliyor (Elektronik, Kırtasiye, Kitap; Kitap boş).
4. **Test et:** Postman'e `postman_collection.json`'ı import et, Collection'a sağ tık → **Run collection**. Her istek beklenen durum kodunu kontrol ediyor; hepsi yeşil olmalı. Koleksiyon art arda tekrar çalıştırılabiliyor, kendi eklediği kayıtları siliyor.

`finalprojedb` ayrı bir veritabanı, Day 27–28'deki `egitimdb`'ye dokunmuyor.

## Endpoint'ler

**Kategori (`/api/categories`)**

| Method | Endpoint | Body | Başarılı | Hatalı |
|---|---|---|---|---|
| GET | `/api/categories` | — | 200, kategori listesi | — |
| GET | `/api/categories/{id}` | — | 200, kategori + ürünleri | 404 |
| POST | `/api/categories` | `CategoryRequest` | 201 | 400 geçersiz, 409 aynı isim var |
| DELETE | `/api/categories/{id}` | — | 204 | 404, 409 içinde ürün var |

**Ürün (`/api/products`)**

| Method | Endpoint | Body | Başarılı | Hatalı |
|---|---|---|---|---|
| GET | `/api/products` | — | 200 | — |
| GET | `/api/products/{id}` | — | 200 | 404 |
| GET | `/api/products/category/{catId}` | — | 200 | 404 kategori yok |
| GET | `/api/products/search?name=xxx` | — | 200 (bulunamazsa `[]`) | 400 `name` yok |
| POST | `/api/products` | `ProductRequest` | 201 | 400, 404 kategori yok |
| PUT | `/api/products/{id}` | `ProductRequest` | 200 | 400, 404 |
| DELETE | `/api/products/{id}` | — | 204 | 404 |

İstek örnekleri:
```json
// POST /api/categories
{ "name": "Elektronik", "description": "Bilgisayar, telefon ve aksesuarlar" }

// POST ve PUT /api/products
{ "name": "Laptop", "price": 15000, "categoryId": 1 }
```

Hata cevapları hep aynı şekilde. Validasyon hatasında ek olarak hangi alanın neden hatalı olduğu da geliyor:
```json
{
  "timestamp": "2026-12-11T14:30:12.345678",
  "status": 400,
  "message": "Geçersiz istek: alanları kontrol edin.",
  "path": "/api/products",
  "errors": { "name": "Ürün adı boş olamaz. Ürün adı 2-100 karakter olmalıdır.", "categoryId": "Kategori (categoryId) zorunludur." }
}
```

## Programdan ayrıldığım ve eklediğim yerler

- **Request/Response ayrımı:** Programdaki yapıda sadece `*Request` DTO'ları var, ama gereksinimlerde "Request/Response ayrımı" yazıyor. Controller'lar entity döndürmek yerine `ProductResponse`, `CategoryResponse` ve `CategoryDetailResponse` döndürüyor. Böylece Day 28'deki `@JsonManagedReference` / `@JsonBackReference` anotasyonlarına gerek kalmadı: `ProductResponse` kategoriyi nesne olarak değil, `categoryId` ve `categoryName` olarak taşıyor, JSON'da döngü oluşmuyor.
- **Fiyat `BigDecimal`:** Para için `double` yuvarlama hatası yapıyor (0.1 + 0.2 ≠ 0.3). `BigDecimal` kullandım, MySQL'de `decimal(10,2)`. `@Min` yerine `@DecimalMin("0.0")` ve `@Digits` kullandım, çünkü `@DecimalMin` ondalıklı sayılar için tasarlanmış.
- **Kategori silme kuralı:** Programda sadece "Kategori sil" yazıyor. İçinde ürün olan kategoriyi silmek ya ürünleri sessizce silerdi ya da veritabanı hatası verirdi (`category_id` zorunlu). Bu yüzden içinde ürün varsa **409 Conflict** ve "içinde N ürün var" mesajı dönüyor. `@OneToMany`'de cascade bilerek yok (Day 28, 5. soru).
- **Aynı isimde kategori:** `POST /api/categories` aynı isim (büyük/küçük harf fark etmez) varsa 409 dönüyor; veritabanında da `unique` kısıtı var, iki istek aynı anda gelirse son savunma o. Bu yüzden `exception/` altında programdakilere ek olarak `ResourceConflictException` var.
- **N+1'e karşı önlem:** `@ManyToOne` LAZY yapıldı, ürün listeleri `@EntityGraph` ile kategorileriyle tek sorguda geliyor, kategori listesinde ürünler yok (4. soru).
- **`spring.jpa.open-in-view=false`:** Entity'ler controller'a hiç çıkmadığı için (DTO dönüyoruz), veritabanı oturumunun istek boyunca açık kalması gerekmiyor. Servis metotları `@Transactional` (okumalar `readOnly`) ve DTO'ya çevirme service içinde yapılıyor.
- **`DataLoader`:** Program istemiyor ama Postman'de hemen denemek için örnek veri ekliyor; sadece veritabanı boşsa çalışıyor.
- **Şifre koda yazılmadı:** `DB_PASSWORD` ortam değişkeninden okunuyor, `.env` `.gitignore`'da.
- **Test:** Sadece uygulamanın açılabildiğini kontrol eden `contextLoads` testi var (H2 ile, MySQL gerekmiyor). Servis/controller testleri "Bir Sonraki Adımlar" kısmında.

## Teknik Sorular

**1. Katmanlı mimari neden önemlidir? Her katmanın sorumluluğu nedir?**
Katmanlı mimaride her sınıfın tek bir işi var ve sadece bir altındaki katmanı tanıyor:
```
İstemci → Controller → Service → Repository → MySQL
```
- **Controller:** HTTP'yi bilen tek katman. İsteği alıyor, `@Valid` ile kontrol ediyor, service'i çağırıyor, durum kodunu seçiyor (201, 204...). İş kuralı ve veritabanı kodu yok.
- **Service:** İş kuralları burada: "kategori yoksa 404", "içinde ürün olan kategori silinemez", "aynı isimde kategori olamaz". Transaction sınırı da burada (`@Transactional`). HTTP'yi bilmiyor, sadece exception fırlatıyor.
- **Repository:** Veritabanıyla konuşan tek katman. Spring Data bunu interface'ten üretiyor.
- **Model (entity):** Veritabanındaki tabloların Java karşılığı.
- **DTO:** İstek ve cevabın şekli.

Önemi: bir değişiklik tek bir yerde kalıyor. Day 22'de listeyi veritabanıyla değiştirirken `ProductController`'a hiç dokunmadım, Day 27'de H2'den MySQL'e geçerken Java kodu neredeyse hiç değişmedi. Ayrıca her katman ayrı test edilebiliyor (service test edilirken veritabanı yerine sahte repository verilebiliyor) ve iş kuralı tek bir yerde olduğu için kopyalanmıyor.

**2. DTO kullanmasaydık ne gibi sorunlar çıkardı?**
Entity'leri doğrudan alıp döndürürdük:
- **Sonsuz döngü:** `Category` → `products` → `Product` → `category` → ... Jackson `StackOverflowError` ile çöküyordu. Day 28'de bunu `@JsonManagedReference/@JsonBackReference` ile aşmıştım ama bu, entity'yi JSON kuralıyla kirletiyor ve ürünün JSON'ında kategori kayboluyordu.
- **İç yapı dışarı sızıyor:** Tablo/sütun değişince API de değişir ve istemciler bozulur. DTO ile ikisi birbirinden bağımsız.
- **İstemci olmaması gereken alanı gönderebilir (mass assignment):** Body'ye `"id": 1` yazan istemci POST'ta mevcut bir kaydı ezebilirdi (Day 22'de buna önlem almıştım). `ProductRequest`'te `id` alanı hiç yok.
- **Her istek için farklı kurallar yazılamıyor:** Validasyon anotasyonlarını entity'ye koyunca hem veritabanı şemasını hem istek kurallarını aynı sınıf taşıyor.
- **Lazy yükleme sorunları:** Entity JSON'a yazılırken lazy alanlar kontrolsüz yükleniyor (N+1 ya da `LazyInitializationException`).

**3. `@ControllerAdvice` olmadan exception yönetimi nasıl yapılırdı?**
Üç yol var, hepsinin dezavantajı var:
- **Her controller metodunda `try-catch`:** Her metot hata yakalayıp `ResponseEntity` oluşturmak zorunda kalıyor, kod tekrarı ve gürültü artıyor (Day 18'de `if/else` ile böyleydi).
- **Her controller'ın içinde `@ExceptionHandler`:** Day 25'te yaptım. Sadece o controller için geçerli; `CategoryController` için tekrar yazmak gerekiyor.
- **`ResponseStatusException` fırlatmak ya da exception sınıfına `@ResponseStatus` koymak:** Durum kodunu belirliyor ama hata cevabının gövdesini her yerde aynı şekilde üretmek zor.

Hiçbirini yapmasaydım Spring kendi varsayılan hata sayfasını (Whitelabel / `/error`) döndürür, çoğu hata 500 olurdu. `@ControllerAdvice` ile bütün hatalar tek sınıfta toplanıyor, hepsi aynı `ErrorResponse` şeklinde dönüyor ve service'ler HTTP'yi bilmeden sadece exception fırlatıyor.

**4. `@OneToMany` ilişkide lazy loading ne anlama gelir? N+1 problemi nedir?**
**Lazy loading:** İlişkili veriler ihtiyaç duyulana kadar yüklenmiyor. `categoryRepository.findById(1)` sadece `categories` tablosunu okuyor; `category.getProducts()` ilk çağrıldığında ayrı bir SELECT çalışıyor. `@OneToMany` varsayılan olarak lazy. Faydası, kullanılmayacak verinin okunmaması. Dezavantajı: `getProducts()` oturum (transaction) kapandıktan sonra çağrılırsa `LazyInitializationException` alınıyor. Bu yüzden DTO'ya çevirmeyi service içinde, transaction açıkken yapıyorum.

**N+1 problemi:** 1 sorguyla N kayıt çekip, sonra her biri için ayrıca bir sorgu daha çalışması:
```
select * from categories              -- 1 sorgu, 10 kategori geldi
select * from products where category_id = 1
select * from products where category_id = 2
...                                   -- 10 sorgu daha → toplam 1 + 10
```
100 kategori olsaydı 101 sorgu olurdu. `show-sql=true` ile konsolda görülüyor. Bu projede önlemler:
- `GET /api/categories` listesinde ürünler yok (`CategoryResponse`), böylece her kategori için ürün sorgusu çalışmıyor. Ürünler sadece tek kategori istenince (`/api/categories/{id}`) gelen `CategoryDetailResponse`'ta var.
- `Product.category` `LAZY`, ürün listeleri `@EntityGraph(attributePaths = "category")` ile kategorileriyle birlikte tek bir `join`'li sorguda geliyor. Yazmasaydım her ürünün kategorisi için ayrı sorgu çalışabilirdi.
- Gerekirse `join fetch` içeren `@Query` de aynı işi yapıyor.

**5. Bean Validation neden controller'da uygulanır?**
Controller, isteğin uygulamaya girdiği **sınır**. Doğrulamayı burada yapmak:
- Geçersiz veri service'e, iş kurallarına ve veritabanına hiç ulaşmıyor (**fail fast**). `@Valid` bozulursa controller metodu bile çalışmıyor.
- İstemciye hangi alanın neden hatalı olduğunu hemen 400 ile söyleyebiliyorum. Aynı hata veritabanında oluşsaydı 500 olurdu (Day 26'da uzun kategori adıyla gördüm).
- Kurallar DTO'da (`ProductRequest`), yani isteğe özel. Entity'de değil.

Bir sınırı var: Bean Validation sadece "alan biçimi" kurallarını kontrol ediyor (boş mu, negatif mi, kaç karakter). "Bu kategori var mı?", "aynı isim var mı?" gibi veritabanına bakması gereken iş kuralları service'te, hata olarak 404/409 dönüyor.

**6. REST API'de idempotent metotlar hangileridir? Neden önemlidir?**
Bir isteği bir kere ya da birden çok kere göndermek **sunucudaki durumu aynı sonuca** getiriyorsa o metot idempotent:
- **Idempotent:** `GET`, `PUT`, `DELETE` (ve `HEAD`, `OPTIONS`).
- **Idempotent değil:** `POST` (aynı isteği iki kez göndermek iki kayıt oluşturur), genelde `PATCH` de.

Bu projede: `PUT /api/products/5`'i aynı body ile 10 kez göndersem ürün hep aynı halde. `DELETE /api/products/5` ilk seferde 204, ikincide 404 dönüyor. Cevap farklı ama sunucudaki durum aynı ("5 numaralı ürün yok"), idempotentlik cevaba değil duruma bakıyor. `POST /api/products` iki kez gönderilirse iki ayrı ürün oluşuyor.

Önemi: ağ hataları yüzünden istemci isteğin ulaşıp ulaşmadığını bilemeyebilir ve tekrar gönderebilir. İdempotent metotları körlemesine tekrar denemek güvenli; `POST`'ta ise mükerrer kayıt riski var (ödeme gibi yerlerde "idempotency key" kullanılıyor). Proxy ve istemci kütüphaneleri de otomatik tekrar denemeyi buna göre yapıyor.

## Öz Değerlendirme

<!-- TODO: Bu üç cevap taslak. Kendi yaşadığın deneyime göre değiştir. -->

**7. 29 günde en zorlandığım kavram hangisiydi? Neden?**
Entity ilişkileri ve transaction'lar. Java'nın kendisi (OOP, Collections) veya REST'in mantığı oturaklıydı, ama `@OneToMany` / `@ManyToOne`'da `mappedBy`'ın hangi tarafa yazıldığı, foreign key'in neden sadece bir tabloda durduğu, lazy yükleme ve `@Transactional`'ın ne zaman devreye girdiği ilk başta kafamı karıştırdı. Kodda hata görünmeden yanlış çalışabilen şeyler zor: örneğin `save()`'in id doluysa güncelleme yapması, ya da `ddl-auto=update`'in eski sütunu silmemesi. Bunları ancak SQL çıktısına (`show-sql`) ve H2/MySQL tablolarına bakınca anladım.

**8. Hangi konuyu daha fazla araştırmak istiyorum?**
Test yazmayı (JUnit 5, Mockito) ve Spring Security'yi. Şu an API'yi sadece Postman ile elle deniyorum; testler olsa bir değişiklik yapınca bir şeyi bozup bozmadığımı hemen görürdüm. Güvenlik ise gerçek bir projede şart: şu an herkes herhangi bir ürünü silebiliyor.

**9. Bu projeyi bir üst seviyeye taşımak için neler eklerdim?**
- **Testler:** `ProductService` için Mockito ile birim testleri, controller'lar için `@WebMvcTest`, repository için `@DataJpaTest`.
- **Swagger / SpringDoc OpenAPI:** Postman koleksiyonuna ek olarak otomatik API dokümantasyonu.
- **Spring Security + JWT:** Kayıt/giriş, ürün ekleme/silme sadece yetkili kullanıcıya.
- **Sayfalama ve sıralama:** `GET /api/products?page=0&size=10&sort=price`; ürün sayısı artınca `findAll()` yetmez (`Pageable`).
- **Flyway:** `ddl-auto=update` yerine veritabanı değişikliklerini sürümlü SQL dosyalarıyla yapmak.
- **Docker:** Uygulamanın kendisini de `Dockerfile` ve `docker-compose` ile MySQL'le birlikte tek komutla ayağa kaldırmak.
- **MapStruct:** Entity ↔ DTO çevirmelerini elle yazmak yerine otomatik üretmek.
- **Kategori silmede esneklik:** İçinde ürün varsa ürünleri başka kategoriye taşıyarak silme seçeneği.

## Notlar
- Entity'ler katmanlar arasında sadece service'e kadar çıkıyor; controller'lara hep DTO ulaşıyor.
- `@Transactional(readOnly = true)` sınıf seviyesinde, yazan metotlarda `@Transactional` ile geçersiz kılınıyor.
- Hibernate `ddl-auto=update` geliştirme için rahat; production'da Flyway/Liquibase kullanılıyor.
