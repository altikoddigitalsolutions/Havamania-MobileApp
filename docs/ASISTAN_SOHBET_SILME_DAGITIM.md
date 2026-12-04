# Asistan sohbet ve fotoğraf silme bağlantısı

## Amaç ve durum

2 Aralık 2026: Android’de kayıtlı bir sohbet silindiğinde platformdaki konuşma, mesaj ve fotoğrafları için de onay alınacak şekilde yerel bağlantı eklendi. Tekli silme ve kayıtlı geçmişin toplu silinmesi aynı kalıcı kuyruğu kullanır.

Bu değişiklik henüz canlıda doğrulanmadı. `api.havamania.com/v1/chatbot/delete-conversation` için kimliksiz POST kontrolü 404 döndü. 30 Kasım’da teslim edilen 1.3.3 (9) AAB bu yeni silme bağlantısını içermez.

## Mobil backend sözleşmesi

`POST /v1/chatbot/delete-conversation`

- Doğrulama: mevcut Firebase oturumu / Authorization Bearer.
- Kullanıcı kimliği yalnız backend oturumundan türetilir. İstekte `user_id` kabul edilmez.
- Model/asistan rızası silme için gerekmez. Hesap silme devam ediyorsa 409 döner; tüm hesap temizliğinin mevcut akışı devam eder.
- İstek: `{"conversation_id":"UUID"}`.
- 200 yanıt: `{"deleted_conversations":1,"deleted_photos":2}`.
- Zaten olmayan, silinmiş veya başka kullanıcıya ait platform konuşması için platform sözleşmesine göre 200 ve iki sıfır geçerli onaydır.
- Backend, mevcut CHATBOT_BASE_URL / CHATBOT_API_KEY ile platformun `/delete-conversation` ucunu çağırır. Anahtar uygulamaya verilmez.
- Başarılı onay sonrası yalnız o kullanıcı ve konuşmaya ait backend tekrar yanıtı / dondurulmuş istek içeriği temizlenir; mesaj kotası silme nedeniyle değiştirilmez.
- Bekleyen sorunun kota rezervasyonu ile model çağrısı arasına silme girerse eski gövde gönderilmez, ayrılan kota iade edilir.
- Bağlantı hatası, eksik uç, bozuk yanıt ve köprü anahtarı hatası başarı sayılmaz. Anahtar hatası Firebase 401 olarak iletilmez. Ham sunucu yanıtları / anahtarlar loglanmaz.
- Başarı gövdesi 4 KB ile sınırlı; yönlendirme ve otomatik ağ tekrarı yok. Tekrar Android’in kalıcı kuyruğundan aynı konuşma kimliğiyle yapılır.

## Yayımlanacak backend dosyaları

- `backend/app/services/assistant_conversation_delete.py` (yeni).
- `backend/app/api/v1/routes/assistant_photos.py` (yeni uç).
- `backend/app/api/v1/routes/chatbot.py` (rezervasyon sonrası silme kontrolü).
- Mevcut `assistant_photos.router` zaten `/chatbot` altında kayıtlıdır; router.py için ek bağlantı gerekmez.
- Şema veya migration değişikliği yok. Mevcut Docker dağıtımınızda güncel backend imajını oluşturup servisi yenileyin. Veritabanı volume silmeyin.
- Canlı sunucudaki eski yamayı Git sürümüyle karşılaştırın; yalnız eski iki fotoğraf ucunu taşıyan dosyaya dönmeyin.

## Android işlemi

1. Silme niyeti kullanıcıya bağlı Room kuyruğuna yazılır, kayıt görünümden ve gönderme kuyruğundan saklanır.
2. Platform silme onayı alınır.
3. Firebase belge silme onayı alınır.
4. Yerel kayıt silinir; geri eklemeyi engelleyen işaret korunur.

Toplu silmede uzak ve yerel kayıt kimlikleri ilk uzak silmeden önce diske alınır. Her konuşma ayrı tamamlanır; kesintiden sonra bitenleri tekrar baştan beklemek yerine kalan kuyruk sürdürülür. Firebase aşaması başarısız olursa platform çağrısı aynı kimlikle güvenle yeniden yapılır. Ön plandaki ekran ile WorkManager aynı HistoryDeletionProcessor ve HistoryOperationLock kilidini kullanır. Yeni istekte, aynı kilit altında önce WorkManager işi kalıcılaştırılır, sonra Room silme niyeti yazılır; iş bu yazıdan önce boş kuyruk tarayıp bitiremez. Uygulama/giriş başlangıcında eski bekleyen istekler için de iş yeniden kaydedilir.

Eski, UUID olmayan belge kimlikleri platformda geçerli bir konuşmayı adlandıramaz; bunlar yalnız Firebase / yerelde temizlenir. Önceki sürümlerde tamamlanmış işaretlenen silmeler için geriye dönük platform temizliği bu değişiklikte otomatik başlatılmaz. Başka cihazın yeni istekle aynı eski konuşmayı tekrar oluşturması ve platformda kalıp uygulamada kayıtlı olmayan konuşmaların toplu keşfi ayrı açık konulardır.

## Kabul kontrolü

- Kimliksiz POST 404 yerine 401 vermeli.
- Ayrı, silinmesi sakıncasız bir test konuşması / fotoğrafı kullanın. Kullanıcının mevcut gerçek sohbetlerini kabul testi için silmeyin.
- Sohbeti silin; panelden kaybolduğunu ve eski fotoğraf okumasının 404 not_found döndüğünü doğrulayın.
- Aynı silmeyi tekrarlayın: 200 / sıfırlar alınmalı.
- Ağ kesintisi / Firebase hatası / yeniden açılışta niyet kaybolmamalı.
- Başka kullanıcı kimliği enjekte edilememeli ve başka kullanıcı verisi etkilenmemeli.
- Yerel testler canlı kabul yerine geçmez. İzole PostgreSQL migration ve yarış testleri 3 Aralık tarihinde geçti. Yeni mobil sürümle canlı uçtan uca deneme ayrıca yapılmalı.

## Açık sohbetin temizlenmesi

Android açık sohbeti kullanıcı ve konuşma bazında Room silme işaretine bağlar. Silme başladığında mesajlar, taslak, fotoğraf önizlemeleri ve bekleyen gönderim temizlenir; o konuşmadan geç gelen yanıt yayımlanmaz. Toplu geçmiş silme yeni, kaydedilmemiş sohbeti tekrar tekrar sıfırlamaz. Bu iyileştirme de 30 Kasım tarihli 1.3.3 (9) AAB’de bulunmaz.

Kayıtlı sohbet detay ekranı da silme işaretini izler; hazır mesajlar ve açık tam ekran görsel kaldırılır. Yalnız Firebase’den gelen detaylar toplu silme işaretiyle gizlenir. Hesap / rota değişiminde eski Ready sonucu çizilmez ve geç fotoğraf yanıtı kabul edilmez.


## Arka plan yeniden deneme

- İş yalnız internet bağlantısı varken Android WorkManager zamanlamasına göre çalışır. Artan bekleme aralığı 30 saniyeden başlar; kesin çalışma saati vaat edilmez.
- Bir deneme en çok 90 saniye sürer; süre aşımı veya geçici sunucu hatasında niyet saklanır ve yeniden deneme istenir. Silme uçlarının yayımlanmamış olması da başarı sayılmaz.
- WorkManager verisinde sohbet metni, fotoğraf, token veya ham UID bulunmaz; yalnız hesap özeti saklanır. İş, o an giriş yapan hesabın özetiyle eşleşmiyorsa kuyruk üzerinde işlem yapmaz.
- Çıkış/hesap değişiminde önceki hesabın işleri iptal edilir; Room niyetleri o hesap tekrar giriş yapana kadar korunur. Tam hesap temizliğinde ilgili iş iptal edilir ve Room hesap temizliğinin koruması uygulanır.
- Ön plan ve arka plan birbirinin silme kodunu çoğaltmaz. Bildirim/token toparlanması, yoğun silme kuyruğunu beklememesi için ayrı uygulama işinde başlatılır.
- Uygulamayı son kullanılanlardan kapatmak veya sistemin süreci sonlandırması, kalıcılaştırılmış işi tek başına silmez. Android’in **zorla durdurma**, uygulamayı kaldırma veya işletim sistemi kısıtlamaları ayrı sınırlardır; bunlar altında kesintisiz çalışma garantisi verilmez.

Arka planda tamamlanan doğrudan silme isteği, açık ekranda ek dokunuş gerektirmeden yeniden doğrulanır; hata ve tekrar düğmesi kaldırılır, liste yenilenir. Kalıcı kuyruğa hiç yazılamamış isteğin hatası, yeni işlemin hatası veya başka hesabın durumu bu olayla temizlenmez. Otomatik toparlanmanın silme aşamasından kalan ortak uyarısı da yalnız tüm bekleyen silmeler tamamlanınca temizlenir; gerçek kayıt gönderme hataları ve gönderilmeyi bekleyen kayıtlar korunur.

Yerel doğrulama: 1041 JVM ve 16 hedefli cihaz testi geçti. Android, silme yanıtındaki Retry-After süresini hesap özeti anahtarıyla kalıcı saklar. Ön plan ve Worker süre dolmadan silme çağrısını başlatmaz; yeni işin ilk gecikmesine de süre uygulanır. HTTP 429 ve Retry-After içeren 503 desteklenir. Backend köprüsü 429 ve Retry-After içeren 503 yanıtlarında beklemeyi güvenli sayısal başlıkla aktarır; HTTP tarihleri de desteklenir. Hata gövdesi okunmadan durum/başlık değerlendirilir. Bekleme aynı cihaz açılışında monoton sayaçla ölçülür; saat ileri/geri değişimi etkilemez. Yeniden başlatmada veya açılış kimliği okunamadığında süreç değişiminde, güvenilir süre kaybolduğu için kayıtlı bekleme yeniden başlatılır (en çok 24 saat). Eski, yalnız tarih içeren kayıtlar bir kez 24 saatlik korumaya taşınır. Bu tercih ek beklemeye neden olabilir. Canlı dağıtım doğrulaması açıktır.


3 Aralık backend bekleme doğrulaması: genel paket 349 geçti / PostgreSQL ortamı gerektiren 13 atlandı; ardından büyük hata gövdesi senaryoları dahil son silme paketi 27/27 geçti. Ruff (I001/SIM117 dahil) temiz. Bu değişiklik yereldir; canlı dağıtım yapıldığı anlamına gelmez.

3 Aralık saat dayanıklılığı: son kaynaklarla 1051 JVM ve 9 hedefli cihaz testi geçti. Testler izole hesap anahtarları ve kontrollü saat kullanır; gerçek kullanıcı sohbeti silinmez.


3 Aralık PostgreSQL doğrulaması: geçici, yalnız localhost üzerinden erişilen ayrı PostgreSQL 16 audit veritabanında 14 migration/eşzamanlılık testi geçti. Yeni regresyon testi, rezervasyon commit'i ile tekrar verisinin sonradan yazılması arasına sohbet silme girdiğinde eski sorunun yeniden modele gönderildiğini önce gösterdi. Sohbet/tekrar verisi kota rezervasyonuyla atomik kaydedilerek aralık kapatıldı; eski istek 409 request_expired alıyor, modele gitmiyor, hak iade ediliyor. Yeni migration gerekmiyor. Tüm backend paketi PostgreSQL dahil 365 geçti, atlanan test yok; FCM kaynaklı mevcut 4 deprecation uyarısı sürüyor. Canlı dağıtım ve ayrı test sohbetinde uçtan uca kabul açık.


## Eski tamamlanmış silmelerin temizliği
Room 24→25 geçişinde korunan bireysel UUID silme işaretleri bir kez yeniden bekleyen duruma alınır. Mevcut WorkManager/oturum koruması aynı hesabın temizliğini tamamlar. Silme işaretleri korunur; kayıtlar geri görünmez. Boş toplu işaret veya bilinmeyen/bozuk kimlikten hedef üretilmez. Daha önce temizlenmiş UUID için idempotent 200/sıfırlar sözleşmesi gerekir. Yerel kimliği kaybolmuş veya yalnız platformda kalan sohbetlerin keşfi ayrıca açıktır. Eski AAB bu geçişi içermez.

Eski silme geçişi doğrulaması: 1051 JVM ve 26 hedefli cihaz testi geçti (0 atlama / 0 hata). Test yalnız izole veritabanları ve sahte platform/Firebase silme işlemleriyle yapılır; canlı kabul yerine geçmez.


## Sunucu yokluğunun yerel olarak korunması
Tam ve sunucu onaylı snapshot, önceden aynı sürümü onaylanmış bir sohbetin artık bulunmadığını gösterirse yerel tamamlanmış silme işareti korunur. Bu, sonraki eski görüntünün sohbeti geri getirmesini engeller; yeni uzak silme isteği üretmez. Yerel yazıyla çakışan/eski nesil görüntüler yokluk veya boş liste onayı veremez. Başarılı gönderimden sonra dinleyici yenilenir. Bekleyen yerel değişiklikler korunur. Bu davranış, tüm cihazlar için ortak sunucu tombstone sözleşmesinin yerine geçmez.

Senkronizasyon doğrulaması: son kaynaklarla 1054 JVM ve 24 hedefli cihaz testi geçti; atlama/hata yok. Bekleyen toplu silmenin bilinen hedefleri, sunucu yokluğu uzlaştırmasıyla düşürülmez. Canlı çok cihazlı kabul bu testlerle yapılmış sayılmaz.


## Bekleyen sohbet yazıları
Yeni Android gönderimi transaction içinde temel sunucu sürümünü kontrol eder. Bilinen sürüm uzakta silinmişse yeniden oluşturmaz; başka sürümün üzerine yazmaz. Aynı içerik kayıp onay sonrası güvenle doğrulanır. Çakışan kayıt yerelde pending kalır ve ayrı mesaj gösterilir; diğer kayıtlar devam eder. Bu istemci koruması, ortak sunucu silme işareti ve eski istemciler için kural yaptırımının yerine geçmez. Çakışma çözüm ekranı ve canlı çok cihaz kabulü açıktır.

Sürüm kontrollü gönderim doğrulaması: 1062 JVM + 14 Room/hesap cihaz testi geçti; ayrıca demo Auth/Firestore emülatöründe tablette gerçek SDK senaryosu OK (1 test) ile geçti. Tek kazananlı eşzamanlı yazma, kayıp onay, eski sürüm, bilinen uzak silme, legacy kimlik uyumu ve A–B kuralları doğrulandı. Sonraki yerel öncelik: kullanıcıya iki sürümü karşılaştırıp güvenli seçim yaptıran çakışma çözüm ekranı. Canlı kabul ve ortak sunucu silme işaretleri açıktır.


## Kullanıcı kontrollü çakışma çözümü
Bekleyen karttan karşılaştırma açılır. Kullanıcı bir sürüm seçip ayrıca onaylar; seçimden önce hiçbir veri değişmez. Sunucu seçimi yalnız incelenen yerel pending satırın değişmediği durumda uygulanır. Yerel seçim kalıcı yeni sürüm oluşturur ve incelenen sunucu içeriği transaction içinde tekrar doğrulanır. Kayıt değişirse seçim durur; yenileme gerekir. Uzak kayıt yoksa yerel veri korunur; yeniden oluşturma yapılmaz. Karşılaştırma mesaj metinlerini ve ek sayılarını içerir. Canlı kabul ve tüm istemcileri bağlayan sunucu protokolü hâlâ açıktır.

Karşılaştırma kabulü: 1069 JVM + 14 hedefli cihaz testi geçti. Gerçek demo Firebase SDK testi, incelenen içerik sonradan değişirse yazılmadığını doğruladı. Arayüzler açık/koyu ve gerçek sistem %150 font ölçeğinde kontrol edildi; font önceki %110 değerine döndürüldü. Tam karşılaştırma yalnız iki mevcut sürüm için yapılır; uzak kayıt yoksa yerel veri korunur. Seçim onayı kaybının otomatik sonuç uzlaştırması ve canlı çok cihaz kabulü ayrıca açık.

## Seçim onayı kaybını doğrulama
Bağlantı hatası/zaman aşımı sonrası seçim tekrar gönderilmez. Güncel Room kaydı ve gerekirse Source.SERVER okuması ile tam içerik doğrulanır; yalnız değişmemiş bekleyen satırın onay metadatası tamamlanır. Silme/hesap değişimi/yeni düzenleme eski onayı engeller. Kanıt yoksa sonuç belirsiz gösterilir ve güncel karşılaştırma istenir. 1081 JVM + 15 doğrudan cihaz testi + demo Firebase SDK 1 testi geçti. Canlı çok cihaz kabulü, ortak sunucu protokolü ve pencere kontrast denetimi açıktır.
