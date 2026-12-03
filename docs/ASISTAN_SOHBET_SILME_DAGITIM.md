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
- Yerel testler canlı kabul yerine geçmez. Gerçek PostgreSQL yarış kontrolü ve yeni mobil sürümle uçtan uca deneme ayrıca yapılmalı.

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
