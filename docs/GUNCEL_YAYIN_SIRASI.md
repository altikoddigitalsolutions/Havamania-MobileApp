# Güncel yayın sırası — 20 Kasım 2026

## 30 Kasım 2026 — Güncel kısa durum

- Son push: 7458d20; teslim edilmiş paket 1.3.2 / versionCode 8. Bu dosya değiştirilmedi.
- Sonraki yerel kaynaklar: seyahat seçimi geri yükleme, sohbet kaydetme hesap/konuşma kapsamı ve profil hata uyarısının hesap/hata kapsamı. Henüz push veya yeni AAB yok.
- Son ortak Kotlin/JVM sonucu: 1013 test, sıfır hata/atlama. Son cihaz koşusu profil hata penceresi için 4/4; önceki seyahat ve kaydetme penceresi sonuçları aşağıdaki tarihli kayıtlardadır. Bunlar tam uygulama/Firebase uçtan uca kabulü değildir.
- Eski sohbet fotoğrafını yeniden okumak için platform sözleşmesi ekipten beklenir. Mevcut oturum önizlemesi eski görsel indirmeyi tamamlamaz.
- Gerçek hesap/izin/senkronizasyon, PostgreSQL migration, yayın servisleri/yasal-mağaza işleri ve Play iç test/16 KB runtime gibi önceki açık kabuller korunur. Bu tur yapılmış sayılmaz. Tarihli kayıtlar ve önceki sekiz yayın paketi aşağıda tutulmuştur.

## 28 Kasım — Eski sohbet fotoğrafı okuma sözleşmesi bekleniyor

Kullanıcı gerekli sözleşmeyi ekipten isteyecek. Geçmiş/yeniden açılış fotoğrafları maddesi açık tutulur; mevcut oturum önizlemesi bu kabulün yerine geçmez. Kaynakta yetkili indirme ucu bulunmadığı için varsayımsal URL veya kalıcı dosya kopyası eklenmedi. Bağımsız yerel sorunlardan devam edilebilir.

## 28 Kasım — Güncel fotoğraf durumu

Kullanıcı yükleme, model yorumlama ve panel kaydını doğruladı. Önceki ekip dönüşü bekleme kaydı bu bildirimle güncellendi. Şimdiki iş mesaj içi önizleme/büyütme; geçmiş görseller için yetkili okuma sözleşmesi ayrıca açık. Önceki kayıtlar tarihsel kanıt olarak korunur.

## 27 Kasım — Kullanıcı kararı: fotoğraf canlı kabulü ekip dönüşüne kadar beklemede

V26-2 açık kalır; kullanıcı isteğiyle sunucu ekibinden dönüş gelene kadar bu iş atlanacak. Canlı fotoğraf veya dağıtım denemesi yapılmayacak. Sıradaki bağımsız iş: V26-6 ön koşulu olarak asistan seyahat bağlamının Room değişiklikleri ve tarih geçişleriyle güncel tutulması. Çoklu seyahat seçimi, rota bağlamı ve güvenli yönlendirmeler ayrıca açık; bu ön koşul bunların tamamlandığı anlamına gelmez.

## 27 Kasım — Kullanıcı öncelik değişikliği: V26-2 FOTOĞRAF ÖNCELİK 1

Asistana fotoğraf gönderememe sorunu diğer geliştirmelerin önüne alındı. Canlı upload → attachment_id → ask/model kabulü tamamlanmadan kapanmaz. Yerel Android/backend/platform sözleşmesi ve hata ayrımı öncelikle doğrulanacak; mevcut yalnız yerel test sınırı korunuyor. V26-6-R ve diğer maddeler sırada, ancak fotoğraf çözümünü ertelemeyecek.


## 27 Kasım — V26-6-R Güzergâhı bilen asistan (kullanıcı onaylı yeni alt adım)

Durum: Kullanıcı onayladı; V26-6 veri/eylem kapsamına eklendi, henüz uygulanmadı. Önceki inceleme notundaki onay bekleme durumu bu kayıtla güncellendi. V26-2 canlı fotoğraf kabulü ve diğer açık yayın maddeleri korunuyor.

- [ ] R1 — Doğru seyahati/rotayı seçme: seçili seyahat ve rota kimliği/sürümü kullanılmalı. Birden fazla uygun seyahatte seçim istenmeli; belirsiz soruda rastgele ilk rota alınmamalı. Rota yoksa hesaplama/rota açma seçeneği sunulmalı. Geçmiş seyahat, silinen hedef ve değişmiş plan ayrı ele alınmalı.
- [ ] R2 — Yapılandırılmış rota bağlamı: çıkış zamanı, tahmini geçiş/varış saatleri, saat dilimleri, sıralı ara noktalar ve bu noktalara ait zaman damgalı hava/risk verileri mobil–backend–platform sözleşmesine eklenmeli. Koordinat/polylinenın modele gönderilmesi varsayılmamalı; model için gerekli yer adı/kimlik/saat/meteoroloji ile yetinilmeli. Mevcut konum paylaşımı ve izin politikası korunmalı; yalnız kullanıcıya ait ilgili veri paylaşılmalı.
- [ ] R3 — Kaynağa dayalı yanıt: “Akhisar civarında kaçta olacağım, hava nasıl?”, “Hangi kesimde yağış/rüzgâr riski var?” gibi sorular verilen rota örnekleriyle yanıtlanmalı. Saatler kesin varış garantisi gibi sunulmamalı; veri yok/eski/kapsam dışı ise açıklanmalı. Yakındaki şehir havası, güzergâh üzerindeki doğrulanmış nokta havası gibi sunulmamalı. Riskli ara kesimler yalnız başlangıç/varış özetiyle atlanmamalı.
- [ ] R4 — Alternatif çıkış saati: “İki saat geç çıksam?” sorusunda desteklenen rota/hava hesabı yeniden çağrılıp aynı rota ve ilgili zamanlarla karşılaştırılmalı. Model eski yanıttan yeni saat/hava uydurmamalı. Kota/zaman aşımı/çevrimdışı/eksik veri durumları açıkça gösterilmeli; öneri kullanıcı onayı olmadan seyahat kaydını değiştirmemeli.
- [ ] R5 — Yapılandırılmış uygulama eylemleri: rotayı aç, ilgili risk noktasını haritada göster, seyahat/rehberi aç. Eylem sürümlü izinli listeden gelmeli; mobil kullanıcı sahipliğini, rota sürümünü ve nokta varlığını doğrulamalı. Serbest URL/uydurulmuş nokta çalıştırılmamalı. Eski konuşmadaki düğme değişmiş/silinmiş rotaya aitse güncelleme/seçim istenmeli. Çift tıklama ve geri dönüş güvenli olmalı.
- [ ] R6 — Kapsam ve test: sıfır/tek/çok rota, aynı şehir/farklı tarih, çok durak, gece/tarih/saat dilimi geçişi, tahmin sınırı, eksik/eski ara nokta, rota değişikliği, A–B izolasyonu, kapalı izin, yeniden deneme ve kayıp bağlantı. Alternatif saat hesabı gerçek hesaplayıcı/sahte servisle doğrulanmalı. Önce yerel sözleşme/işlev testleri; canlı platform kabulü ayrıca yetkilendirilmiş test ortamında. Harita ve seçim butonları telefon/tablet/büyük yazı/erişilebilirlik açısından test edilmeli.

İş paylaşımı: mobil gerekli rota anlık görüntüsünü ve eylemleri hazırlar; backend izin/sahiplik/şema/limitleri doğrular; platform bağlamı kullanır, gerekirse desteklenen yeniden hesaplama aracını ister ve yapılandırılmış eylem döndürür. Sadece asistan paneli talimatıyla tamamlanmış sayılmaz. Desteklenmeyen canlı trafik/kapalı yol/tesis bilgisi mevcutmuş gibi vaat edilmemeli; böyle kaynaklar ayrıca entegre edilmedikçe kullanılmamalı.


## 26 Kasım — V26-6 Veriye dayalı asistan ve güvenli uygulama yönlendirmeleri

Durum: Kullanıcı kapsamı onayladı; sıraya eklendi, uygulanmadı. V26-2 canlı fotoğraf kabulü ile V26-3/4/5 işleri korunur. Mobil, backend ve asistan platformu ortak sözleşmesi gerekir; panel talimatı tek başına yeterli değildir. Platform erişimi yoksa karşı ekibe alanları, eylemleri ve hata durumlarını içeren sözleşme hazırlanacak.

- [ ] Aşama 1 — Veri anlama ve belirsizlik: yalnız mevcut kullanıcıya ait, izin kapsamında gerekli verilerle çalış. Tek yaklaşan seyahatte şehir/tarihi açıkça belirt; birden fazla uygun kayıtta seyahat seçimi sun. Rastgele ilk kaydı seçme. Sıfır kayıt, aynı şehirde farklı tarih, geçmiş/yaklaşan/iptal edilmiş kayıt ve tarih aralığı senaryolarını kapsa. “Diğeri”, “ikinci seyahatim”, “orada”, “bir gün sonrası” ifadeleri önceki seçeneklere ve seçili kayda bağlansın; belirsizlik devam ederse yeniden sor.
- [ ] Aşama 1 — Hava ve kişiselleştirme: tahmin kapsamı/veri zamanı/saat dilimi/eski veri kontrolü; kapsam dışı tarihte kesin tahmin üretme. İzinli tercihlerden gerçek öneri üret; kişiselleştirme kapalıyken profil/sağlık/seyahat verilerini platforma gönderme. Kullanıcının açıkça seçtiği seyahatin bağlam olarak paylaşım politikasını mevcut izin sözleşmesiyle netleştir.
- [ ] Aşama 2 — Yapılandırılmış eylemler: seyahati, rehberi, rotayı ve geçmiş seyahatleri açma; seyahat yoksa oluşturma, şehir yoksa şehir ekleme ekranına yönlendirme. Buton etiketi ve hedef tutarlı olsun. Serbest metin/URL yerine sürümlü, izinli eylem listesi ve kayıt kimliği kullan; bilinmeyen eylemi çalıştırma. Mobilde sahiplik, kayıt varlığı ve hedef doğrulansın. Silinmiş/değişmiş kayıt için güvenli açıklama ve güncel seçim sunulsun; hızlı çift tıklama ve geri dönüş navigasyonu test edilsin.
- [ ] Aşama 3 — Daha sonra kullanıcı onaylı yazma işlemleri: oluşturma/tarih değiştirme/silme önce somut önizleme ve açık onay gerektirir. Tekrar gönderimde mükerrer işlem oluşmasın. Bu aşama ilk okuma/yönlendirme kapsamından sonra ele alınacak; model yanıtı tek başına işlem yetkisi değildir.
- [ ] Güvenlik ve dayanıklılık: hesap değişimi/çıkışında önceki kullanıcı bağlamını temizle; sunucuda A–B veri izolasyonu uygula. Eski konuşma/eskimiş buton, çevrimdışı durum, eksik izin, yetkisiz hedef, silinen kayıt, geciken yanıt ve yeniden açılış senaryolarını kapsa. Bağlamı gerekli veriyle sınırla; kayıt içeriklerini talimat olarak kabul etme ve gizli veri loglama.
- [ ] Kabul testleri: sıfır/tek/çok seyahat, aynı şehir farklı tarih, geçmiş liste filtreleri, bağlam devamı, tahmin sınırı, kişiselleştirme kapalı, A–B hesap ayrımı, silinmiş hedef, bilinmeyen eylem, çift tıklama ve geri dönüş. Önce sahte platform/yerel testler; canlı uçtan uca kabul ayrıca yetkilendirilmiş test ortamında. Telefon/tablet, büyük yazı, tema ve erişilebilir butonlar görsel olarak doğrulansın. Yerel sözleşme testi canlı platform kabulü sayılmaz.


## 26 Kasım 21:52 — V26-5 Asistan açılışı: soru tekrarları ve işlevsel görsel yenileme

Kullanıcının WhatsApp Image 2026-11-26 at 21.52.35.jpeg görseli ve AiChatComponents/AiChatScreen gönderim kodları incelendi. Bu iş sıraya eklendi; bu tur ürün metinleri/yerleşimi değiştirilmedi. İlgili çalışma mevcut asistan/kişiselleştirme ve tüm ekranlarda görsel bütünlük paketine bağlıdır.

Doğrulanan tekrarlar: FeatureCards içindeki Hava durumunu yorumla ve QuickSuggestions içindeki Bugün hava nasıl? aynı todayWeatherPrompt sabitini gönderiyor. Seyahat havasını değerlendir ve Seyahatim için hava uygun mu? aynı tripWeatherPrompt sabitini gönderiyor. Yaklaşan seyahat kartının Sor düğmesi şehir/tarih eklenmiş bir hava sorusu gönderiyor; tam metin aynı olmasa da seyahat hava sorusuyla niyetçe örtüşüyor. Günlük öneri ver kartının gerçek mesajı yalnız Bugün ne giymeliyim?; geniş vaat/dar işlev tutarsızlığı var. Yağmur ve yarın soruları farklı alt ihtiyaçlardır, sırf hava kategorisinde diye körlemesine kaldırılmamalı; ancak görünür özetin tekrarını üretmemeli.

- [ ] **V26-5-Tasarım — Kullanıcının zorunlu görsel yenileme talebi.** Bu iş yalnız soru metinlerini değiştirmekle kapanmaz. Asistan başlangıcı; daha şık, bütünlüklü ve işlevsel bir ekran olarak yeniden düzenlenmeli. Önce mesaj yazma/fotoğraf ekleme ve az sayıda net öneri görünür olmalı; hava/seyahat bağlamı daha kompakt sunulmalı. Karşılama ve kalıcı bilgi bantları gereksiz yer kaplamamalı. Tekrarlı çerçeveler/iç içe dikdörtgenler ve doygun turuncu yüzey yığılması giderilirken bölümler birbirine karışmamalı. Tipografi, satır uzunlukları, boşluklar, hizalama, ikonlar, buton durumları ve görsel hiyerarşi tutarlı olmalı. Mesaj giriş alanının boş yüksekliği ve klavye/alt menü ilişkisi ölçülüp düzeltilmeli. Tüm temalarda okunaklı kontrast; telefon/tablet/yatay/büyük yazıda taşmayan düzen, 48 dp hedef ve ekran okuyucu kabulü zorunlu. Öncesi/sonrası görseller gerçek cihazda incelenmeli; işlev testleri ve görsel kabul ayrı kaydedilmeli. Bu madde tasarım uygulanıp görsel olarak doğrulanmadan tamamlandı işaretlenemez.
- [ ] **V26-5 — Tekrarsız, bağlama uygun, daha şık asistan başlangıcı.** Öncelikli öneri: Neler yapabilirim ve Hızlı sorular bloklarını aynı soruyu farklı adla sunan iki alan olarak tutmak yerine tek, düzenli bir öneri alanında birleştir. Her seçenek farklı bir işi başlatsın; başlık ve gerçekten gönderilen soru birebir aynı niyeti taşısın. Örnek birbirinden ayrılacak ihtiyaçlar: dışarı çıkmak için uygun saat aralığı, kıyafet hazırlığı, yarının bugünle farkı; seyahat varsa tek bir şehir/tarih bağlı seyahat değerlendirmesi. Bunlar taslak örneklerdir; kesin metinler uygulanırken tekrar ve veri kapsamı kontrol edilsin. Seyahat kartı ayrıca aynı hava sorusunu üçüncü kez göndermek yerine plan/rehber bağlamına erişim sağlayabilir. Fotoğraf yorumlama ancak V26-2 gerçek aktarım kabulüyle çalışır hale geldikten sonra görünür işlev olarak tanıtılmalı.
- [ ] Hava kartı ve bugünün özeti aynı sıcaklık/durum bilgisini art arda tekrarlamasın; tek kompakt bağlam başlığı ve gerekirse gerçekten ek değer veren kısa özet kullanılsın. Karşılama, tercihler bildirimi, seyahat ve hava bağlamı arasındaki hiyerarşi sadeleştirilsin. Tercihler kaydedildi ifadesi gerçek kayıt/izin durumuna bağlı olmalı; kişiselleştirme kapalıyken uygulanıyormuş izlenimi verilmemeli.
- [ ] Turuncu temada iç içe/tekrarlayan çerçeveler, yüzey/arka plan ayrımı, uzun boş giriş alanı ve metin ölçekleri ele alınsın. Kartları tümüyle sınırlarını kaybettirerek kaldırmak yerine okunaklı gruplama, boşluk ve az sayıda belirgin eylem kullanılsın. Yazım, cümle düzeni, ikon ve yazı tipi tüm asistan akışıyla tutarlı olsun.
- [ ] Kabul: şehir/hava/seyahat yok-var, yükleniyor/hata/eski veri/çevrimdışı, farklı tarih ve kullanıcı, kişiselleştirme açık-kapalı; Türkçe metin ve gerçek gönderilen prompt eşleşmesi; aynı/aynı niyetli görünür önerilerin tekilleştirilmesi; izin gereksinimi ve mesaj kotası hakkında yanıltıcı davranış olmaması. Tek dokunuş tek soru üretmeli, gönderim sırasında tekrar engellenmeli. Telefon/tablet/yatay, büyük yazı, klavye, tüm mevsim ve açık/koyu temalarda kontrast/taşma/48 dp hedef ve ekran okuyucu kontrolü yapılmalı. Veri olmayan durumda öneriler bilgi uydurmayı teşvik etmemeli.

Sıra: V26-1'in son yerel navigasyon düzeltmesi üst kayıtta; V26-2 fotoğraf aktarımı → V26-3 varsayılan açık rehber → V26-4 otomatik tema → V26-5 asistan başlangıcı. Yeni kullanıcı bildirimi önceki başlıklarla birlikte korunur; hiçbir açık kabul bu kayıtla tamamlandı sayılmaz. Uygulama kodu değiştirilmedi, bu madde için test/push/AAB üretilmedi.


## 26 Kasım — V26-1 Soru sor sonrası Hava'ya dönememe: yerel kök hata düzeltildi

Video sırası gerçek NavController, üretim WeatherBottomBar, accountTabOptions ve navigateFromActiveScreen kullanılarak izole Activity üzerinde yeniden üretildi. Hava → Soru sor → Asistan → alt Hava regresyonu düzeltme öncesi başarısız oldu; alt Hava dokunuşu loglandı, beklenen Hava rotasına 10 saniyede dönülemedi. Hava kökü tutulurken bu köke restoreState=true ile dönmek, öneriden açılan Asistanın kaydedilmiş sekme durumunu geri getiriyordu. accountTabOptions artık hedef rotayı zorunlu alır; Hava hedefinde restoreState=false, diğer sekmelerde true kullanılır. saveState ve launchSingleTop korunur. Ana alt menü ve profil → seyahat çağrıları güncellendi.

Son doğrulama: 948 JVM hatasız; SM-T500 Android 12 AccountEntryNavigationDeviceTest 7/7 hatasız/atlamasız (5 dk 56 sn). İki yeni regresyon gerçek alt menü ile öneriden dönüşü; Hava/Takvim/Profil/Asistan arasında iki tur geçişi, seçili radyo/gerçek rota eşleşmesini, asistan taslağının korunmasını, gerçek Activity.recreate sonrası devamı ve kökte fazladan geri yığını olmamasını kapsar. Önceki giriş, profil gecikmesi, hesap değişimi ve sekme testleri de aynı yedili koşuda geçti. Test fixture'ına isteğe bağlı alt menü eklendi; ziyaret gözlemi controller gibi hesaba göre sıfırlanır. Destinasyon gövdeleri test işaretçileri/yerel taslaktır; gerçek HomeScreen/AiChatViewModel/Firebase/AI sunucusu kullanılmaz.

Bu V26-1'in çekirdek navigasyon düzeltmesi ve yerel kabulüdür. Gerçek uygulama gövdelerinde devam eden HTTP isteği, izin penceresi ve klavye/inset kombinasyonları, hızlı dokunuşlar ve process-death kabulü açık tutulur; bu testler tam canlı ekran kabulü sayılmaz. Başka kullanıcının verisine veya servislere dokunulmadı. USB ekran ayarı önceki 0 değerine döndürüldü. Düzeltme henüz commit/push/AAB olarak teslim edilmedi; mevcut 1.3.1/v7 (55cddc9) dosyası bu son navigasyon değişikliğini içermez. Sıradaki ana kullanıcı bildirimi V26-2 gerçek fotoğraf yükleme hatasıdır; V26-3 rehber ve V26-4 otomatik tema korunur.


## 26 Kasım 21:42 kullanıcı video/görsel bildirimi — dört açık iş

Kaynaklar yerelde incelendi: WhatsApp Video 2026-11-26 at 21.42.45.mp4 (15,16 sn; ses kullanılmadan zaman damgalı karelerle), WhatsApp Image 2026-11-26 at 21.42.46.jpeg, 21.42.45 (1).jpeg ve 21.42.45.jpeg. Görseller/video depoya eklenmedi. Bu kayıt mevcut başlıkları yeniden açar/günceller; önceki kontroller bu gerçek kullanım bildirimlerini kapatmış sayılmaz. Bu tur uygulama kodu değiştirilmedi.

- [ ] **V26-1 / Öncelik 1 — Soru sor sonrası alt menüden çıkılamaması (navigasyon/UI).** Videoda yaklaşık 2,7 sn'de Hava önerisinden Asistan açılıyor; yaklaşık 5,5–11 sn arasında Hava ve Takvim dokunuşları Asistan ekranını değiştirmiyor. Yaklaşık 12,4 sn'deki üst geri hareketinden sonra 13,8 sn'de Hava açılıyor. Kullanıcının bildirimi doğrulandı; kalıcı uygulama kilitlenmesi diye değil, bu giriş yolundan sonra alt sekme geçişinin çalışmaması diye takip edilir. İlk düzeltme sırası budur. Öneriden doğrudan navigasyon ile alt sekmelerin popUpTo/saveState/restoreState ilişkisi, seçili sekme/gerçek rota eşleşmesi ve dokunmayı yakalayan örtüşen katmanlar incelensin; ilk incelemede kök neden henüz doğrulanmamıştı; son yerel düzeltme/kabul üst kayıttadır. Kabul: gerçek Home → Soru sor → Asistan → Hava/Takvim/Profil ve dönüş; gönderme beklerken, hata/izin penceresi, klavye açık/kapalı, hızlı çift dokunuş ve yeniden oluşturma. Başka sekmeye geçince eski öneri kendiliğinden Asistanı yeniden açmamalı.
- [ ] **V26-2 / Öncelik 2 — Asistana fotoğrafın gerçek aktarımı hâlâ başarısız (mevcut canlı fotoğraf kabulü).** Görselde bir fotoğraflı kullanıcı mesajı oluşuyor, ardından “Fotoğraf yüklenemedi. Bağlantınızı kontrol edip tekrar deneyin.” çıkıyor. Seçim/hazırlık ile HTTP yükleme ayrı aşamalardır; önceki beş cihaz testi canlı aktarımı kapsamıyordu. Bu hata kapanmış sayılmaz. Görsel kesin kök neden vermez; AiAssistantRepository bazı HTTP hatalarını aynı genel mesajda toplar. Backend /v1/chatbot/attachments dağıtım/yönlendirme durumu, güvenli HTTP hata kodu ayrımı, proxy gövde/zaman sınırı, oturum/rıza ve platform /upload ayarları izlenmeli. Başarısız yükleme izinli yerel sahte HTTP testinde aynı kodla yeniden üretilmeli; canlı test yalnız ayrıca yetkilendirilmiş test hesabı/ortamıyla. Kabul: JPEG ve PNG seç → upload 201 → aynı kullanıcı attachment_id ile ask 200 → modelde/panelde fotoğraf; bağlantı kesme ve yeniden denemede tamamlanan yükleme yinelenmemeli. Anahtar/fotoğraf baytları loglanmamalı. Bu önceki B5-4/asistan entegrasyonu canlı kabulünün yeni somut kanıtıdır, ayrı tamamlandı maddesi değildir.
- [ ] **V26-3 / Öncelik 3 — Mevcut seyahatte rehber varsayılan açık olmalı (önceki otomatik rehber bildirimi).** Kullanıcı her seferinde Rehberi aç'a basmak istemiyor; ilgili seyahatin rehberi kendiliğinden görünmeli, Rehberi kapat ile kapanmalı. Görselde mevcut İzmir–Balıkesir kaydının rehberi kapalı. Kodda expandedGuideId ekran başlangıcında null; kayıt başarı yolunda saved.id atanması mevcut. Dolayısıyla önceki yeni kayıt otomatik açma kabulü, mevcut plan/ekrana dönüş davranışını kapatmaz. Seçili/ilgili mevcut plan, ilk yükleme, farklı tarihler ve telefon/tablet yerleşimi için varsayılan açılış ele alınmalı. Kullanıcının manuel kapatması aynı ekran oturumunda recomposition, senkronizasyon veya tekrar veri yüklenmesiyle bozulmamalı; başka kullanıcıya/yanlış seyahate taşınmamalı. Seyahat yok, yükleme hatası, filtre/arşiv ve birden fazla plan durumları da kapsansın.
- [ ] **V26-4 / Öncelik 4 — Görünüm listesine Otomatik (mevsime göre) eklenmeli (özellik/UI).** Görselde yalnız İlkbahar/Yaz/Sonbahar/Kış/Açık/Koyu var. Kodda AppTheme.AUTO ve getSeasonalTheme mevcut, fakat SettingsView görünüm listesi AUTO'yu açıkça filtreliyor. Kullanıcı bu seçeneği görebilmeli ve tekrar seçebilmeli. Kabul: seçim kaydı/yeniden açılış/hesap ayrımı; mevsim ay sınırları, uygulama açıkken ve arka plandan dönerken geçiş; cihaz tarihi/saat dilimi değişimi; manuel mevsim/açık/koyu seçimlerinin korunması; büyük yazıda kaydırma ve seçili radyo durumu. Bu ayara sistemin açık/koyu temasını izleme anlamı verilmemeli; istenen mevsim takibidir.

İş sırası: V26-1 → V26-2 (yerel hata kodu/kontrat, canlı dağıtım ayrı kapı) → V26-3 → V26-4. Diğer sekiz yayın paketi ve açık çoklu fotoğraf/HEIC/recreate/güvenlik/yasal kontroller silinmedi. İlk bildirimde dört kabul açıktı; V26-1 çekirdek navigasyonunun son yerel düzeltme sonucu üst kayıttadır. V26-2/3/4 ve V26-1 kalan tam ekran senaryoları açık. Son 1.3.1/versionCode 7 AAB 55cddc9 commit'inden teslim edildi; bu yeni bildirimlere ait bir düzeltme içerdiği iddia edilmez.


## 26 Kasım — Gerçek sistem fotoğraf seçicisi ve güvenli açılış

Kullanıcı onayıyla AiChatScreen seçici kodu ortak rememberAssistantPhotoPicker bileşenine taşındı; izole debug fixture gerçek üretim seçicisini kullanır. ActivityNotFoundException ve SecurityException güvenli hata mesajına çevrilir; bekleyen token temizlendiği için yeniden açılış engellenmez. Seçici açıkken ikinci launch engellenir. Açılıştaki token sonuç gelene kadar korunur; mevcut ViewModel token/UID kontrolü devam eder. Bu son korumalar teslim edilmiş 26da94a / 1.3-v6 AAB içinde yoktur; sonraki AAB gerekir.

SM-T500 Android 12 / Google medya modülünde son AssistantPhotoPickerSystemTest koşusu 5/5 hatasız/atlamasız (4 dk 9 sn): gerçek aç/iptal; gerçek test fotoğrafını seçme/hazırlama/önizleme/kaldırma; açılış token'ini koruma (fixture-A/B, gerçek Firebase hesapları değil); hızlı iki launch ile tek pencere; seçici yok/erişim reddi istisnalarını yakalama (iki hata sentetik). JVM 948/948 geçti. Önceki dokuzluk koşuda mevcut dört fotoğraf testi geçti, yeni seçim testi otomasyon/test verisinde takıldı; test uyarlandıktan sonra beş seçici testi yeniden başarılı oldu. Eski dört test son beşlikte tekrar koşulmadı.

Test yalnız kendi geçici MediaStore JPEG kaydını okur; dönen URI kendi kayıt adı veya yerel medya kimliğiyle eşleşmeden hazırlanmaz. Kayıt finally içinde silindi. Kullanıcının galeri fotoğrafları okunmadı/gönderilmedi; hesap, sunucu veya model çağrısı yapılmadı. Test Activity yalnız debug manifestinde, exported=false. USB ekran ayarı önceki 0 değerine döndü. İlk derlemedeki fixture alanı uyumsuzluğu güncel kaynakla derlenerek giderildi. Test verisinde yayımlama sonrası kabul edilmeyen DATE_TAKEN güncellemesi kaldırıldı; zaman insert sırasında verilir. Kullanılmayan test yardımcı metodu temizlendi.

Açık: aynı seçicide çoklu 4/5 fotoğraf; mevcut ek varken iptal; HEIC/HEIF/cloud URI cihaz matrisi; gerçek Activity/process recreate; ViewModel/Firebase A-B oturum geçişi; tam asistan rıza-yükleme-yanıt/geçmiş ve canlı sahiplik/silme kabulü. Bu yerel kanıt tam canlı akışı veya tüm cihazları kapatmaz. Değişiklikler yerel; push/yeni AAB yok.


## 26 Kasım — Fotoğraf alınırken hesap silinmesi / izin iptali yarışı

Dosya gövdesi alınırken User satırının kaldırılması, db.expire_all sonrası current_user.id erişiminde ObjectDeletedError ve sunucu hatası oluşturuyordu. Yeni API regresyonu düzeltme öncesinde bu hatayla başarısız oldu. Kimlik await öncesinde düz str olarak yakalanır; gövde alındıktan sonra hesap varlığı/silme durumu bu kimlikle kilitli sorgudan yeniden kontrol edilir, ardından güncel izin okunur. Silinen kullanıcıya 409 account_deletion_pending, bu sırada izni geri çekilen kullanıcıya 428 consent_required döner; platform upload çağrılmaz. İzin reddinde dört yükleme yuvasının da serbest kaldığı ayrıca doğrulandı.

İlgili fotoğraf/izin paketi 38/38; son tam backend 292 geçti, 13 PostgreSQL testi atlandı, dört mevcut FCM bağımlılık uyarısı var. Ruff (önbelleksiz) ve diff kontrolü başarılı. Bu kanıt geçici SQLite veritabanında, gövde okuma sırasında durum değiştiren API testidir; PostgreSQL iki oturum/kilit yarışı ve canlı hesap silme akışı kabulü ayrıca açıktır. Gerçek servis veya gerçek kullanıcı verisine dokunulmadı. Değişiklik backend tarafında ve yereldir; yeni AAB/push/dağıtım yapılmadı, teslim edilmiş 1.3/v6 AAB değişmedi.

Tablet bu turun sonunda R9WNC0ZN2EJ olarak yeniden bağlı görüldü. Bir sonraki cihaz işi gerçek Photo Picker seçimi/iptali, fotoğrafın asistan girişine dönüşü ve hesap/ekran değişiminde geç seçici sonucunun korunmasıdır. Önceki HEIC, tam ekran, canlı aktarım/silme ve Play iç test kabulleri açık tutulur.


## 26 Kasım — Fotoğraf yüklemede bozuk multipart gövdesi dayanıklılığı

İç içe message/rfc822 taşıyan yaklaşık 40 KB bir dosya isteği eski email.BytesParser yolunda RecursionError üretiyordu; regresyon testi düzeltme öncesinde başarısız oldu. Gövde artık yalnız tek file alanını kabul eden, bellek içinde çalışan python-multipart callback ayrıştırıcısıyla işlenir. İç içe MIME, ikinci alan, tekrarlı başlık, 8 KB üstü başlık ve eksik kapanış reddedilir; ham ikili içerik ve sınır metnine benzeyen dosya baytları aynen korunur. Ayrıştırma ASGI ana döngüsü yerine worker thread üzerinde yapılır. 8 MB dosya/30 saniye okuma/dört aktif istek/on yükleme-dakika limitleri ve diske yazmama korunur. Docker'ın pyproject.toml yolu ile requirements.txt aynı test edilen alt sürüme (python-multipart 0.0.22) yükseltildi.

Son yerel tam backend sonucu: 290 geçti, ayrı PostgreSQL ortamı isteyen 13 test atlandı, dört mevcut FCM bağımlılık deprecation uyarısı var. Yeni yedi regresyon dahil fotoğraf paketi toplam 23 testtir. Ruff başarılı. Tablet bağlı olmadığından gerçek Photo Picker/tam asistan ve HEIC cihaz kabulleri bu tur çalıştırılmadı; sırada korunuyor. Gerçek servis çağrısı yapılmadı. Bu backend düzeltmesi yereldir; dağıtım/push yapılmadı.

Önceki teslim güncellemesi: 4fadb87 entegrasyonu GitHub'a gönderildi. Sonrasında 26da94a commit'inden 1.3 / versionCode 6 imzalı AAB hazırlandı; paket com.havamania.mobile, minSdk 24, targetSdk 36 ve beklenen 58:9C:…:89:BC upload sertifikası doğrulandı. R8/lintVital, ZIP/imza/manifest ve altı ELF64 kütüphanesinde 16 KB statik LOAD hizalaması geçti. Dosya İndirilenler/Havamania-1.3-v6-26da94a.aab. Bu tur Android kaynakları değişmedi; AAB geçerli. Play iç test, 16 KB runtime cihaz ve canlı fotoğraf aktarımı/sahiplik/silme kabulü açık. Sürüm artışı commit'i hâlâ yerel; son backend düzeltmesi bu AAB'nin parçası değil, sunucuda dağıtılmalıdır.


## 26 Kasım — Asistan fotoğraf eki sözleşmesi geldi; uygulama entegrasyonu

Fotoğraf API belgesi bekleme işi kapandı. Platform v4 sözleşmesine göre Android seçim/önizleme/kaldırma, bellek içinde hazırlama, backend /attachments yüklemesi ve /ask attachment_ids aktarımı eklendi. Fotoğraf-only mesaj ve fotoğraflı selamlaşma uzak asistanı kullanır. Kısmi yükleme tekrarları tamamlanmış kimlikleri korur; süreç kaybında eksik fotoğraflarla gönderim engellenir. Hesap/sohbet değişimi ve izin geri çekme belleği temizler. Teknik sözleşme: ASISTAN_PLATFORM_KOPRUSU.md son bölüm; OpenAPI ve API referansı güncellendi.

Kanıtlar: backend toplu koşu 278 geçti/13 PostgreSQL testi atlandı; sonraki hedefli regresyon 60/60, son fotoğraf ve yavaş gövde paketi 16/16; Ruff başarılı. Android önceki kaynak koşusunda 948 JVM + SM-T500 üzerinde dört izole cihaz testi hatasız/atlamasız. Son kaynaklardaki HTTP/account-token ve geçersiz fotoğraf hata eşlemesi JVM derlemesinden geçti. Son görsel düzeltme sonrası SM-T500 dört fotoğraf testi yeniden 4/4 hatasız/atlamasız geçti (3 dk 13 sn). Sonbahar 320 dp yüzde200 yazı ve koyu tema normal yazı görselleri gözle incelendi; mesaj alanının düşük kontrastlı Material varsayılan renkleri tema textPrimary rengine bağlandı. Bu izole bileşen kabulüdür; tam gerçek asistan/Photo Picker kabulü değildir. USB ekran ayarı 0 olarak geri yüklendi.

Açık kabul: platform /upload dağıtımı ve hedef backend deployment; proxy gövde/zaman sınırı ve çok-worker ortak hız sınırı; gerçek Photo Picker ve HEIC/HEIF cihaz matrisi; tam asistan ekranında rıza–yükleme–yanıt–geçmiş akışı; canlı A–B fotoğraf sahipliği ve hesap silme temizliği; fotoğraf işleme için gizlilik/izin metni ve mağaza veri beyanı kabulü. Canlı kullanıcı/model/platform çağrısı yapılmadı. Yeni AAB/push yok. Tarihsel kayıtlardaki “fotoğraf şeması bekleniyor” ifadeleri bu güncel kayıtla aşılmıştır.


## 18 Kasım — Güncel ilerleme özeti

Genel tamamlanma yüzdesi hesaplanmış değildir. Sekiz ana paketin son yayın kabulü hâlâ açıktır; bu, yalnız sekiz küçük adım kaldığı anlamına gelmez. Eski 59/22/37 sayımı tarihsel kayıttır ve bugünkü yüzdeye çevrilemez. Artan test sayısı, tüm ekran veya üretim senaryolarının aynı oranda tamamlandığını göstermez. Güncel tamamlandı/yerelde doğrulandı/canlı kabul bekliyor envanteri tüm alt maddeler için yeniden sayılmadan yüzde vermek güvenilir olmaz.

Son yerel kanıtlar: 631 JVM, on üç normal Android SDK senaryosu ve üç izole profil hata arayüz testi; 34 yerel Firestore/Storage kural testi; gerçek TCP kesintisi ve commit sonrası yanıt kaybıyla üretim otomatik kurtarma; iki ayrı süreçte aynı hesap/kalıcı kuyruğun otomatik kurtarılması. Bunlar ayrı koşu ve tarihlerdeki kanıtlardır, bu tur hepsi yeniden koşulmadı. Yerel emulator/fixture kabulü canlı kabul yerine geçmez.

Başlıca açık yayın kapıları: canlı asistan/backend/Firebase bağlantısı ve kuralların hedef ortam kabulü; çok cihaz/hesap silme/izin senaryolarının tam uygulama akışı; tüm ekran ve durumların telefon/tablet/görsel/erişilebilirlik kabulü; hava/güzergâh, bildirim, performans ve mimarinin kalan kontrolleri; servis kapasitesi ile yasal/mağaza beyanlarının kapanışı; son kaynakları içeren imzalı R8 AAB, 16 KB ve Play iç test kabulü. Ayrıntılı sekiz paket ve kullanıcı bildirimleri aşağıda korunur.

4 Kasım tarihli ana kontrol listesi sayımı 59 geniş kabul maddesinin 22’sini tamamlandı, 37’sini açık gösteriyordu. Bu tarihsel sayım güncel bug veya kalan adım sayısı değildir; aşağıdaki yeni alt kabuller de ayrıca izlenir. Son yerel alt düzeltmeler canlı/çok cihazlı/yayın kontrollerini kendiliğinden kapatmaz. Ayrıntılı kaynak: YAYIN_ONCELIKLERI.md ve YAYIN_DURUM_RAPORU.md.

## Beş kullanıcı bildirimi için açık kapanış işleri

Bu alt liste mevcut sekiz çalışma paketine bağlıdır; aynı sorunlar yeni bug olarak tekrar sayılmaz. Kodun eklenmesi, cihaz kabulü ve canlı yayın ayrı durumlardır. Yerel iş sırası aşağıdadır; canlı işler mevcut yalnızca yerel test sınırının dışına çıkılmadan tamamlandı işaretlenmez.

- [ ] **B5-1 — Otomatik rehberin tam takvim akışı (paket 3).** Bir sonraki yerel iş: izole test verisiyle telefonda ve tablette seyahat oluştur; başarıdan sonra ek dokunuş olmadan doğru seyahatin rehberinin açılıp görünür alana kaydığını doğrula. Yeni kayıt, düzenleme, farklı tarih/filtre, çift veya geçersiz kayıt, çevrimdışı kayıt, geri hareketi ve hesap değişimi kontrol edilsin. Başarısız kayıtta veya eski hesap cevabında rehber açılmamalı. 11 Kasım yerel devamında gerçek takvim/form/ViewModel/Room ile 7/7 cihaz testi ve 457 JVM testi geçti; 390 dp telefon düzeni, tablet, arşiv filtresi, düzenleme, çift/geçersiz kayıt ve eski odak yarışları doğrulandı. Fiziksel telefon, gerçek Firebase A→B oturum değişimi ve süreç yeniden oluşturma kabulü açık. Ayrıntı: 11_KASIM_OTOMATIK_REHBER_TESTI.md. Sonraki bağımsız yerel iş B5-2.
- [ ] **B5-2 — Konumdan hava ekranına uçtan uca dayanıklılık (paket 5).** Gerçek tablette yaklaşık konumla şehir çözümü geçti; bu sonuç korunur. İzin penceresinden hava ekranına ilk kurulum akışı, hassas/yaklaşık izin, reddetme/kalıcı ret, GPS kapalı, konum bulunamaması, çevrimdışı, ayarlardan izin verme ve hesap değişimi ayrı doğrulansın. Otomatik şehir ile tahmin aynı konuma ait olmalı; izin yokken manuel şehir seçimi erişilebilir kalmalı. 11 Kasım devamında ret/ayarlar/GPS açıklamaları, tek arama, ilerleme, manuel geri dönüş ve UID bazlı süreli otomatik şehir önbelleği eklendi. 466 JVM testi hatasız; son toplu cihaz turu 9/10, yaklaşık şehir çözümü tekil tekrar 1/1 geçti. GPS yeniden açıldıktan hemen sonraki ilk konum sonucunun bir kez alınamaması açık bulgu olarak korunur. Tam HomeScreen–hava servisi çevrimdışı soğuk açılış ve gerçek oturum/telefon/süreç kabulü açıktır. Ayrıntı: 11_KASIM_KONUM_DAYANIKLILIK_TESTI.md. Bir sonraki yerel iş bu ilk konum/çevrimdışı tam ekran kabulüdür.
- [ ] **B5-3 — Tüm ekranlarda görsel kapanış (paket 3).** Ortak kartlar ve hava ölçümleri düzeltildi; özel Surface/kart kullanan ekranlar dahil ekran matrisi tamamlanmalı. Şehir ve seyahat yok/var, yükleme/hata/çevrimdışı durumları; telefon/tablet, açık/koyu/mevsimsel tema, yatay, klavye ve büyük yazı kontrol edilsin. İç içe gereksiz çerçeve, taşma, düşük kontrast ve yanlış dokunma alanı kalmadığı ekran bazında kaydedilmeli. Genel görsel kabul açık.
- [ ] **B5-4 — Asistan izinlerinin canlı hesap kabulü (paket 1; canlı ortam bağımlılığı).** Yerel kontrolcü/dokunma testleri geçti. Bilgisayardan DNS ve kimliksiz HTTP erişimi doğrulandı (401); bu tablet veya kimlikli işlem kabulü değildir. Yetkili test ortamı/hesabında uygulamaya girişten izin metni alma, onay kaydı, yeniden açılışta kabulü koruma, geri çekme, bağlantı kesintisinde bekleyen geri çekme ve gönderimin engellenmesi uçtan uca doğrulanmalı. Gerçek kullanıcı hesabının izinleri yerel test kapsamında değiştirilmez.
- [ ] **B5-5 — Güncellenebilir rehberin canlıya alınması (paket 4/7; yayın bağımlılığı).** Firestore kuralları doğru projeye dağıtılmalı ve doğrulanmış sürümlü içerik yetkili yayın aracıyla yayımlanmalı. Daha yeni sürüm açık rehbere yansımalı; eski/yanlış konumlu/geçersiz/süresi dolmuş içerik reddedilmeli. Yeniden açılışta önbellek, çevrimdışı kullanım ve süre dolumu cihazda doğrulanmalı. Editoryal sorumlu ve güncelleme takvimi belirlenmeli; otomatik veri çekme tek başına yeni içerik üretmez. Altyapı hazır, canlı yayın yapılmadı. Yayın yönergesi: REHBER_YAYINLAMA.md.
- [ ] **B5-6 — Yayınlanan uygulamada son kabul (paket 8).** Bu düzeltmeleri içeren yeni imzalı sürümle Google Play iç testinde beş akış tekrar doğrulanmalı. Mevcut Play kurulumu ve önceki AAB bu yerel kaynak değişikliklerini içeriyor sayılmaz.

Kanıt ve sınırlar: 11_KASIM_BES_KONTROL.md. Türkiye il/ilçe içerik kapsamı, ilgi alanlarına göre öneri seçimi ve canlı etkinlik uygunluğu mevcut rehber kuyruğunda ayrıca açıktır; bu altı kapanış işine dahil edilerek kaybolmaz.

## Ana çalışma paketleri

| Öncelik | Çalışma paketi | Açık kapanış koşulu |
|---|---|---|
| 1 | Asistan izinleri ve platform bağlantısı | 11 Kasım yerel düğme testleri geçti; bilgisayardan DNS ve kimliksiz izin uç noktası erişimi doğrulandı (401). Tablette kimlikli canlı izin metni, kayıt/geri çekme ve asistan istek sözleşmesi kabulü açık (B5-4). |
| 2 | Bildirim dayanıklılığı | Aktif teslim sırasında liste temizleme yarışı yerelde doğrulandı. Dokunma sonrası okundu ve sayaç davranışı yerelde doğrulandı. Gerçek tepsi, izin, kanal ve Activity yaşam döngüsü açık. |
| 3 | Tüm ekran ve durumların görsel denetimi | İlk açılışta Hava ekranının takılması ve Takvim’e geçişte iki ekran görünümü öncelikli alt maddeler. Ayrıca boş/dolu/yükleme/hata ve çevrimdışı durumlar, telefon/tablet, açık/koyu/mevsimsel tema, yatay kullanım, klavye, büyük yazı, TalkBack, yazım, tipografi ve geçişler. |
| 4 | Hesap, Firebase ve senkronizasyon | A/B izolasyonu, silme/kurtarma, profil/şehir/seyahat/AI/tercih senkronizasyonu, çok cihaz çatışmaları ve avatar/Storage/Blaze. |
| 5 | Hava, güzergâh ve kişiselleştirme | 10 gün/48 saat, saat dilimi, eksik/eski veri ve kritik riskler; tercihlerle karşılaştırmalı gerçek kişiselleştirme. |
| 6 | Mimari, performans, temizlik ve güvenlik | Native/RN/FastAPI/network/depolar, async/iptal, bellek/recomposition, ölü/mükerrer kod, sırlar/loglar/kurallar, PostgreSQL dağıtım provası, teknik borç. |
| 7 | Üretim ve mağaza hazırlıkları | Servis lisans/kota/kapasite/gözlemleme, KVKK/gizlilik/koşullar/silme URL, Play Console kuruluşu ve mağaza beyanları. |
| 8 | Release ve son kabul | Gerçek imzalı R8 AAB, 16 KB cihaz/emülatör, release dayanıklılığı ve Google Play iç test/pre-launch. |

Sekiz satır bir çalışma sırasıdır; her paket alt test ve dış ortam bağımlılıkları içerir. Kullanıcı tercihi yalnız yerel testtir. Canlı hesap/izin değişikliği, ücretli plan veya mağaza işlemi yapılmış sayılmaz.

**6 Kasım tablet bildirimi · İlk açılışta Hava ekranı (açık).** Uygulama ilk açıldığında Hava ekranı beklenen içeriğe geçmiyor. Başka sekmeye geçip Hava’ya dönünce içerik geliyor. Soğuk açılışta ekran ve veri yükleme yaşam döngüsü, kayıtlı şehir olan ve olmayan durumlar ile bağlantılı ve çevrimdışı koşullar ayrı test edilecek. Kabul ölçütü, ilk açılışta sekme değiştirmeye gerek kalmadan uygun tahmin, şehir seçimi veya yeniden denenebilir hata durumunun gösterilmesi.

**6 Kasım tablet bildirimi · Takvim sekmesine geçiş (açık).** Takvim düğmesine bir kez dokunulduğunda önce bir ekran, ardından üstüne ikinci bir ekran geliyormuş gibi görünüyor. İlk geçiş ve başka sekmeden geri dönüş, kayıtlı seyahat olan ve olmayan durumlarda test edilecek. Gezinme yığını, geçiş animasyonu ve ilk veri yüklemesinde ekranın nasıl değiştiği ayrı incelenecek. Kabul ölçütü, tek dokunuşla Takvim’in açılması ve veri yüklenirken ekran katmanlarının üst üste görünmemesi veya içeriğin sıçramaması.

**6 Kasım uygulama genelinde gezinme ve ekran geçişleri (açık, öncelik 3).** Hava, Takvim, Asistan ve Profil sekmeleri dahil, ekran açan düğmeler, kartlar, menüler, bildirimler, geri hareketi, diyaloglar ve alt paneller tek tek incelenecek. Tek dokunuş, hızlı ardışık dokunuş, ilk açılış, geri dönüş ve boş/dolu/yükleme/hata durumları telefon ve tablette ayrı doğrulanacak. Gezinme yığınında çift hedef oluşması, geçişte iki ekranın üst üste görünmesi ve veri geldikten sonra içeriğin sıçraması ayrı kaydedilip düzeltilecek.

Bu tur doğrulaması: 403 JVM testi (0 hata), debug APK ve SM-T500 Android 12 üzerinde 9/9 izole Compose testi başarılı (3 yeni bağlı controller+gerçek touch + 6 mevcut dialog testi). Üç yeni JVM testi busy kapatma/late result, single-flight reopen, geri çekme intent'inin korunması ve stale save cevabının pencereyi yeniden açmamasını doğrular. Yeni cihaz testleri hata ekranındaki Tekrar dene, Uzak asistan izinlerini geri çek ve Vazgeç/Kapat düğmelerini performTouchInput ile çalıştırır; gateway sahte, gerçek hesap/servis değişmedi. Gerçek uygulamadaki eşzamanlı tüm düğme tepkisizliğinin ve backend erişim hatasının kök nedeni henüz doğrulanmadığından geniş sorun açık.

4 Kasım retry/revoke devamı: hızlı başarısız isteğin çalışmadı gibi görünmesine karşı işlem bazlı Deneme N geri bildirimi eklendi. Gerçek servis ve üretim UI sorunu öncelik 1 olarak açıktır. Doğrulama: 404 Android JVM testi (0 hata), debug APK, SM-T500 Android 12 üzerinde 10/10 Compose testi (4 gerçek dokunma etkileşimi + 6 dialog regresyonu) ve 22 yerel backend izin/platform testi başarılı (2 mevcut bağımlılık uyarısı). Yeni test, hızlı aynı hata sonrasında Deneme 2 ve Deneme 3 görünürlüğünü ve gerçek retry sayısını doğrular; JVM testi retry/revoke işlem sayısı ve hesap sıfırlamasını kapsar. İlk cihaz koşusunda 6 test Compose ağacına erişemedi (4 geçti); aynı paket tekrarında 10/10 geçti. Backend testlerinde gerçek HTTP engellendi; canlı erişim ve gerçek hesap izin değişikliği yapılmadı.

4 Kasım izin incelemesi: Oturum başlangıcındaki izin yüklemesi sürerken kullanıcı izin penceresini açarsa, onaylı belge geldiğinde pencere artık açık kalır. Yinelenen arka plan yüklemesi pencereyi görünür yapmaz. Tek istek ve açık pencere davranışı yeni JVM testiyle doğrulandı. Toplam 405 JVM testi başarılı, debug APK üretildi. Gerçek tablet ve canlı izin hizmeti doğrulaması açık.

4 Kasım eşzamanlı izin işlemleri: Yükleme veya kaydetme sürerken aynı hesabın geri çekme isteği beklemeye alınırsa geç gelen onay gösterilmez. Geri çekme yeniden denenebilir ve ikinci hesap bu durumdan etkilenmez. Yeni yerel regresyon testi dahil 406 Android JVM testi geçti ve debug APK üretildi. Tablet ve canlı hizmet doğrulaması açık.

4 Kasım eşzamanlı geri çekme: Asistan ve Ayarlar ekranlarından aynı hesap için başlatılan geri çekme işlemleri sırayla yürütülüyor. İlk isteğin başarısı, sonradan başarısız olan isteğin bekleyen kaydını silemiyor. Yeni yerel regresyon testi dahil 407 Android JVM testi geçti, debug APK üretildi. Tablet ve canlı hizmet doğrulaması açık.

4 Kasım oturum geçişi: İzin yükleme, kaydetme ve geri çekme sonuçları ekrana uygulanmadan önce aktif hesap yeniden kontrol ediliyor. A hesabının geç yanıtı, Firebase oturum dinleyicisi sıfırlama yapmadan önce B hesabına geçilmişse atılıyor. Yeni yerel regresyon testi dahil 408 Android JVM testi geçti ve debug APK üretildi. Tablet ve canlı hizmet doğrulaması açık.

4 Kasım izin penceresi hesap ayrımı: Hesap değiştikten sonra eski pencerenin kaydetme, geri çekme ve yeniden deneme işlemleri engelleniyor. Yeni hesap kendi izin metnini ayrı yükleyebiliyor. Yeni yerel regresyon testi dahil 409 Android JVM testi geçti ve debug APK üretildi. Tablet ve canlı hizmet doğrulaması açık.

4 Kasım izin hizmeti hata mesajları: DNS, TLS, zaman aşımı ve HTTP 5xx hataları kullanıcıya ayrı nedenlerle gösteriliyor. Teknik sunucu adresleri hata metnine taşınmıyor. Yeni yerel regresyon testi dahil 410 Android JVM testi geçti ve debug APK üretildi. Tablet ve canlı hizmet doğrulaması açık.

4 Kasım 12:49 tablet geri bildirimi: Tekrar dene, Uzak asistan izinlerini geri çek ve Vazgeç çalışıyor. Deneme 3 ekranındaki adres erişim hatası ayrı takip ediliyor. Android hedefi https://api.havamania.com/v1/chatbot/consent ve depodaki GET/POST yolları eşleşiyor. Yerel backend izin testleri 13/13 geçti (2 bağımlılık uyarısı). Canlı DNS ve HTTPS yerel test kapsamı dışında, kök neden doğrulanmadı.

4 Kasım bildirim yönlendirme: Başka hesaba ait, engellenmiş veya biçimi geçersiz bildirim Intent’leri açılışta bekleyen geçerli yönlendirmeyi değiştiremiyor. 410 Android JVM testi ve SM-T500 Android 12 üzerinde 3/3 izole bildirim testi geçti. Debug uygulama ve test APK’ları derlendi. Gerçek bildirim tepsisinden soğuk ve sıcak açılış ayrıca doğrulanacak.

4 Kasım bildirim açılış sırası: Bildirime dokunma işlemi gezinme yığınında gerçek bir ekran oluşana kadar bekliyor. Giriş ve kişiselleştirme ekranları yönlendirmeye kapalı. Yeni regresyon dahil 411 Android birim testi geçti ve debug APK üretildi. Bildirim tepsisinden soğuk ve sıcak açılışın gerçek cihaz doğrulaması açık.

4 Kasım bildirim ve ekran yeniden oluşturma: Bekleyen bildirim yönlendirmesi Activity kapsamlı ViewModel içinde korunuyor. İşlenmiş istek ikinci yeniden oluşturmada tekrar açılmıyor. SM-T500 Android 12 üzerinde izole ActivityScenario yeniden oluşturma testi dahil 4/4 bildirim cihaz testi geçti. Gerçek bildirim tepsisi ve süreç yeniden başlatma doğrulaması açık.

4 Kasım eski bildirim açılış komutu: Activity geri yüklenirken Android’in eski açılış Intent’i yeniden sıraya alınmıyor. Aynı süreçte bekleyen istek ViewModel’de korunuyor; yeni dokunuşlar normal akıştan geçiyor. SM-T500 Android 12 üzerinde 4/4 izole bildirim testi geçti. Gerçek bildirim tepsisi ve süreç ölümü sonrası bekleyen yönlendirme açık.

4 Kasım bildirim ve hesap silme: Bekleyen bildirim, hesap silme başlayınca iptal ediliyor. Ekran açılmadan hemen önce güncel hesap, oturum ve silme durumu tekrar kontrol ediliyor. Okundu işlemi sırasında başlayan silme için yeni regresyon dahil 412 Android birim testi geçti ve debug APK üretildi. Gerçek bildirim tepsisi doğrulaması açık.

4 Kasım seyahat bildirimi hedefi: Analiz bildirimleri hedef seyahat kimliğini doğrudan kaydediyor. Birincil hedefi eksik veya geçersiz olan seyahat detay kayıtları geçerli ilişkili seyahat kimliğini kullanıyor. Eski bağlantı biçimi destekleniyor. 413 Android birim testi geçti ve debug APK üretildi. Gerçek bildirim tepsisi doğrulaması açık.

4 Kasım seyahat yönlendirme kodlaması: Takvim ve bildirimler seyahat kimliğini ortak rota oluşturucularına ham değer olarak iletiyor. Özel karakterler rota oluşturulurken bir kez kodlanıyor. 414 Android birim testi geçti ve debug APK üretildi. Gerçek bildirim tepsisi doğrulaması açık.

4 Kasım seyahat gezinmesi cihaz testi: SM-T500 Android 12 üzerinde izole Compose NavHost testi geçti. Özel karakter ve yüzde dizisi içeren seyahat kimliği güzergâh ve takvim hedeflerine özgün değeriyle ulaşıyor. Gerçek bildirim tepsisinden uçtan uca açılış açık.

4 Kasım Android bildirim teslimi: SM-T500 Android 12 üzerinde geçici yerel bildirimin sistemdeki PendingIntent'i çalıştırıldı. İlk bildirim izole test Activity'sini açtı, ikincisi aynı Activity örneğine yeni istek olarak ulaştı. 1/1 test geçti. Tepsiye dokunma otomasyonu iki koşuda test satırına erişemedi; gerçek Havamania ekranına tepsiden uçtan uca geçiş açık. Geçici bildirimler ve test kanalı temizlendi.

4 Kasım Asistan hava özeti: Başlık ve sıcaklık metni sadeleştirildi, Türkçe küçük harf dönüşümü düzeltildi ve metinler Android kaynaklarına taşındı. 414 Android birim testi ve debug APK derlemesi başarılı. Yeni metnin cihazda görsel kontrolü açık.

4 Kasım Asistan hava özeti cihaz kontrolü: Eski veri Son kaydedilen hava özeti başlığıyla ayrılıyor. SM-T500 Android 12 üzerinde yüzde 200 yazı ölçeğiyle açık temada güncel ve koyu temada eski özet için 2/2 izole Compose testi geçti. İlk koşuda kilitli ekran nedeniyle iki test arayüze erişemedi; kilit açıldıktan sonra aynı testler geçti. 414 birim testi ve debug APK derlemesi başarılı.

4 Kasım Asistan hızlı işlem kartları: Dar alan veya büyük yazıda kartlar alt alta, yeterli alanda yan yana. Sabit 9 sp ve iki satır kesmesi kaldırıldı. SM-T500 Android 12 üzerinde 320 dp ve yüzde 200 yazıyla üç kartın görünürlüğü ve soru tetiklemesi doğrulandı. İki hava özeti regresyonuyla birlikte 3/3 cihaz testi geçti. Tam ekran görsel denetimi açık.

4 Kasım Asistan hava kartı: Hava durumunu yorumla kartı sabit Ankara sorusu yerine mevcut hava verisindeki şehri kullanabilen Bugün hava nasıl? sorusunu gönderiyor. SM-T500 Android 12 üzerinde kart etkileşimi ve iki hava özeti regresyonu dahil 3/3 izole Compose testi geçti. Canlı hava yanıtı bu testin kapsamı dışında.

4 Kasım Asistan seyahatli ve seyahatsiz durum: Seyahat havasını değerlendir kartı hızlı seyahat sorusuyla aynı koşula bağlı ve aktif seyahat varsa gösteriliyor. SM-T500 Android 12 üzerinde 320 dp ve yüzde 200 yazı ölçeğinde kartın plansızken gizlenmesi, plan geldiğinde görünmesi ve doğru soruyu göndermesi doğrulandı. 3/3 izole Compose testi geçti.

5 Kasım Asistan mesaj sınırı: 4.000 karakteri aşan taslak korunuyor, alan uyarı gösteriyor ve gönderim devre dışı kalıyor. Android ve backend emoji içeren metinlerde Unicode kod noktalarını sayıyor. 415 Android birim testi geçti, debug APK üretildi. Mesaj alanının klavye açıkken cihaz doğrulaması açık.

5 Kasım Asistan mesaj alanı cihaz testi: SM-T500 Android 12 üzerinde 4.001 karakterlik taslak korunuyor, uyarı görünür ve gönderme kapalı. Metin kısaltılınca uyarı kalkıyor ve yalnız kısa metin gönderim callback'ine ulaşıyor. 4/4 izole Compose testi geçti. Tam ekranda sistem klavyesiyle yerleşim ve canlı gönderim açık.

5 Kasım Asistan ve sistem klavyesi: Launcher Activity için adjustResize eklendi. Asistan ekranında klavye açıkken alt sekme çubuğu gizleniyor ve kapanınca geri geliyor. 415 Android birim testi ve debug APK derlemesi başarılı. Tam ekranda gerçek cihaz klavyesiyle yerleşim doğrulaması açık.

5 Kasım Asistan klavye cihaz testi: SM-T500 Android 12 üzerinde izole kenardan kenara Scaffold ile gerçek sistem klavyesi açıldı. Gönder düğmesinin yukarı taşındığı ve dokunmayla mesajı yerel callback'e ilettiği doğrulandı. 5/5 Compose testi geçti. Tam Asistan ekranında alt sekme çubuğunun gizlenmesi ve yatay yerleşim doğrulaması açık.

5 Kasım Asistan alt boşluğu: Sekme çubuğu açıkken ayrılmış sistem gezinme boşluğu Asistan mesaj alanında ikinci kez uygulanmıyor. Klavye açılınca sekme çubuğu yer ayırmadığından mesaj alanı klavye boşluğunu kendi uyguluyor. 415 Android birim testi ve debug APK derlemesi başarılı. Tam ekran yatay cihaz doğrulaması açık.

5 Kasım Asistan yatay klavye: SM-T500 Android 12 üzerinde izole test Activity'si yataya çevrildi. Gerçek sistem klavyesi açılınca Gönder düğmesi yukarı taşındı ve dokunmayla kısa mesaj yerel callback'e ulaştı. 6/6 izole cihaz testi geçti. Tam Asistan ekranında alt sekme çubuğunun gizlenmesi ve canlı gönderim doğrulaması açık.

5 Kasım Asistan mesaj taslağı: Taslak ekran bileşeni yerine Asistan ViewModel'inde bellekte tutuluyor. Activity yeniden oluşturulurken aynı ViewModel taslağı koruyor, oturum değişiminde ve sohbet sıfırlanırken taslak temizleniyor. 415 birim testi geçti, debug ve cihaz test APK'ları derlendi. Tam Asistan ekranında döndürme ve hesap değişimi cihaz doğrulaması açık.

5 Kasım Asistan taslağı ve izin bekleme: Gönder düğmesi taslağı hemen silmiyor. ViewModel, izin gerekiyorsa metni koruyor ve yalnız istek başladığında hâlâ aynı olan taslağı temizliyor. 415 Android birim testi, debug APK ve SM-T500 üzerinde 6/6 izole Compose testi başarılı. Cihaz testi kabul edilmeyen gönderimde taslağın kaldığını doğruluyor. Gerçek izin hizmetiyle uçtan uca akış açık.

5 Kasım Asistan bekleyen taslak düzenlemesi: Kullanıcı izin bekleyen taslağı değiştirirse veya silerse eski gönderim iptal ediliyor. İzin onayı eski metni göndermiyor; güncel taslak yeni bir gönderim bekliyor. 415 Android birim testi ve debug APK derlemesi başarılı. Bu senaryonun izin hizmetiyle uçtan uca doğrulaması açık.

5 Kasım Asistan eşzamanlı gönderim: Yanıt beklenirken hızlı işlem kartları, hazır sorular ve seyahat kartındaki SOR düğmesi devre dışı. İkinci istek izin akışına alınmıyor, daha önce izin bekleyen istek devam eden iş bitene kadar bekliyor. 415 Android birim testi ve SM-T500 üzerinde 6/6 izole Compose testi geçti.

5 Kasım hava önerisinden Asistan'a geçiş: Asistan meşgulse öneri bekliyor, gönderim akışı isteği kabul edince temizleniyor. Bekleyen öneri hesap değişiminde sıfırlanıyor. 415 Android birim testi ve debug APK derlemesi başarılı. Hava ekranından Asistan'a tam cihaz akışı açık.

5 Kasım Asistan öneri ve izin sırası: Hava ekranından gelen öneri, izin penceresi açıkken veya daha önceki mesaj izin beklerken sırada kalıyor. Önceki mesaj izin sonrası işleniyor ve öneri gönderim boşalınca yeniden değerlendiriliyor. 415 Android birim testi ve debug APK derlemesi başarılı. İzin hizmeti ve öneriyle birleşik cihaz akışı açık.

5 Kasım Asistan konuşma kaydırması: Yeni yanıt geldiğinde konuşmanın sonuna yakın olan kullanıcı için otomatik kaydırma sürüyor. Eski mesajları okurken gelen yanıt konumu değiştirmiyor. Yeni kullanıcı mesajı ve yazıyor göstergesi uygun durumda görünür alana alınıyor. 415 Android birim testi ve debug APK derlemesi başarılı. Uzun konuşma kaydırması için cihaz doğrulaması açık.

5 Kasım uzun Asistan konuşması cihaz testi: SM-T500 Android 12 üzerinde 30 mesajlı izole listede uygulamanın kaydırma davranışı doğrulandı. Eski mesaj okunurken gelen yanıt konumu korudu, liste sonundayken yeni yanıt görünür alana taşındı. 415 Android birim testi ve 7/7 cihaz testi geçti.

5 Kasım Asistan son mesaja dönüş: Uzun konuşmada son öğe görünüm dışında kaldığında Son mesaja git düğmesi gösteriliyor. Düğme son öğeye götürüyor ve hedef görünür olunca gizleniyor. SM-T500 Android 12 üzerinde 7/7 izole cihaz testi ve 415 Android birim testi geçti.

5 Kasım Asistan kaydırma geri yükleme: Önceki mesaj sayısı liste konumuyla birlikte saklanıyor, böylece ekran durumu geri yüklenirken eski mesajı okuyan kullanıcı sona atılmıyor. SM-T500 Android 12 üzerinde Compose kayıtlı durum geri yükleme senaryosu dahil 7/7 cihaz testi ve 415 birim testi geçti.

5 Kasım Asistan geçmiş sohbet hatası: Boş hata ekranındaki Tekrar dene artık aynı kayıtlı sohbeti yeniden yüklemeyi başlatıyor. Hata ekranı karşılama içeriğiyle üst üste gelmiyor ve mesaj alanı bu durumda gizleniyor. 415 Android birim testi ve debug APK derlemesi başarılı. Kayıt yükleme hatasının cihazda uçtan uca doğrulaması açık.

5 Kasım kayıtlı Asistan sohbeti yükleme durumu: İlk açılış ve yeniden deneme sırasında Sohbet yükleniyor göstergesi var. Karşılama kartları ve mesaj alanı yükleme sırasında görünmüyor. 415 Android birim testi ve debug APK derlemesi başarılı. Yavaş yükleme ve yeniden deneme geçişlerinin cihaz doğrulaması açık.

5 Kasım açık kayıtlı sohbet ve ekran yeniden oluşturma: ViewModel aynı sohbeti daha önce yüklediyse yeniden oluşturulan ekranın yükleme çağrısını atlıyor. Devam eden yanıt ve bellekteki mesajlar tekrar yüklemeyle kesilmiyor. Başarısız ilk yükleme yeniden denenebilir. 415 Android birim testi ve debug APK derlemesi başarılı. Tam cihaz akışı açık.

5 Kasım kayıtlı sohbet ilk yüklemesi: Aynı kayıt hâlâ okunuyorsa ekran yeniden oluşturulduğunda mevcut işlem korunuyor. İşlem bitince, başarısız olunca veya iptal edilince yükleme işareti temizleniyor. 415 Android birim testi geçti ve debug APK üretildi. Yavaş yerel yükleme sırasında tam ekran döndürme doğrulaması açık.

5 Kasım kayıtlı sohbet ve izin geri çekme: Geri çekme, cihazdaki kayıtlı sohbet okumasını yarıda kesmiyor. Devam eden asistan yanıtı iptal edilirse bekleme durumu temizleniyor. 415 Android birim testi geçti ve debug APK üretildi. Birleşik cihaz senaryosu açık.

5 Kasım kayıtlı Asistan sohbetini bitirme: Kaydet ve bitir başarılı olduğunda eski sohbet kimliğini taşıyan ekran yeni sohbet ekranıyla değiştiriliyor. Böylece yeni sohbet eski kaydı yüklemeye çalışmıyor. 415 Android birim testi geçti ve debug APK üretildi. Kaydetme sonrası tam cihaz gezinmesi açık.

5 Kasım sohbeti bitirme gezinmesi cihaz testi: SM-T500 Android 12 üzerinde izole NavHost ile eski sohbet kaydının yeni sohbetle değiştirildiği, kimliğin taşınmadığı ve Geri ile geçmişe dönüldüğü doğrulandı. Geçersiz kalan eski ekran callback'i mevcut ekranı değiştirmiyor. 2/2 gezinme testi ve 415 Android birim testi geçti. Gerçek sohbet kaydıyla uçtan uca doğrulama açık.

5 Kasım sohbet kaydederken ekran yeniden oluşturma: Kaydetme artık Compose ekranı ayrılırken iptal edilmiyor, ViewModel ve hesap yaşam döngüsüne bağlı kalıyor. Kaydetme sürerken bekleme penceresi yeniden gösteriliyor. 415 Android birim testi geçti, debug APK üretildi. Gerçek kayıt sırasında ekran döndürme cihaz doğrulaması açık.

5 Kasım yanıt sürerken sohbet kaydı: Yanıt beklenirken Kaydet düğmesi ve onay işlemi devre dışı. Kaydetme başlarken ViewModel'in en güncel mesaj listesi kullanılıyor. 415 Android birim testi geçti, debug APK üretildi. Gecikmeli yanıt ve kayıt geçişi cihaz doğrulaması açık.

5 Kasım sohbet kaydı ve otomatik gönderim: Kaydetme sürerken ve başarı sonucu işlenirken hava önerisi veya izin onayı otomatik mesaj başlatamıyor. Kayıt durumu değişince bekleyen işlem yeniden değerlendiriliyor. 415 Android birim testi geçti, debug APK üretildi. Eşzamanlı kayıt ve öneri senaryosunun cihaz doğrulaması açık.

5 Kasım Asistan geçmiş listesi: Yerel kayıtlar okunmadan boş geçmiş gösterilmiyor. Yerel okuma hatası, tekrar deneme düğmesiyle ayrı gösteriliyor. Başarılı boş sonuç boş geçmiş ekranına gidiyor. 415 Android birim testi ve debug APK derlemesi başarılı. Yükleme ve hata durumları cihaz doğrulaması açık.

5 Kasım Asistan geçmiş listesi cihaz testi: SM-T500 Android 12 üzerinde izole Compose testi yükleme, hata, Tekrar dene ile yüklemeye dönüş ve başarılı boş sonucu doğruladı. 1/1 cihaz testi ve 415 Android birim testi geçti. Gerçek Room okuma hatası bu arayüz testinde oluşturulmadı.

5 Kasım Asistan geçmişi yerel ve sunucu boş durumu: Cihazda kayıt yokken sunucu boşluğu doğrulanmadıysa cihaz kapsamlı mesaj gösteriliyor. Hesap geçmişinin boş olduğu mesaj yalnızca aynı hesaba ait sunucu doğrulamasıyla gösteriliyor. 415 Android birim testi ve SM-T500 üzerinde 1/1 izole cihaz testi geçti. Canlı senkronizasyon açık.

5 Kasım Asistan geçmişi senkronizasyon hatası: Dinleyici hata verirse cihazdaki kayıtlar görünür kalıyor, eski sunucu boşluk doğrulaması kaldırılıyor ve kullanıcı dinleyiciyi yeniden başlatabiliyor. 415 Android birim testi ve debug APK derlemesi başarılı. Canlı Firebase hata ve yeniden bağlanma doğrulaması açık.

5 Kasım Asistan geçmişi uyarı paneli: Senkronizasyon, yükleme ve silme uyarıları listeye bindirilmek yerine ölçülen bir alt alanda gösteriliyor. Uzun içerik panel içinde kaydırılıyor, sabit 100 dp liste boşluğu kaldırıldı. 415 Android birim testi ve debug APK derlemesi başarılı. Büyük yazı ve yatay kullanımda panel ile liste cihaz doğrulaması açık.

5 Kasım geçmiş uyarı paneli cihaz senaryosu: 320 dp yükseklik ve yüzde 200 yazı ölçeğinde son sohbet satırı ile paneldeki yeniden deneme düğmesinin erişilebilirliğini kontrol eden test eklendi. 415 birim testi geçti ve cihaz paketi derlendi. Tablet koşusunda ekran kilitliydi ve iki test arayüz ağacına erişemedi; cihaz doğrulaması açık.

5 Kasım geçmiş paneli yeniden test: Tablet kilidi açıldıktan sonra SM-T500 Android 12 üzerinde 2/2 cihaz testi geçti. 320 dp yükseklik ve yüzde 200 yazıyla son sohbet satırı görünür kaldı, uyarı panelindeki yeniden deneme düğmesine kaydırılıp dokunulabildi ve düğme liste alanıyla çakışmadı.

5 Kasım Asistan geçmişi silme sırasında kartlar: Kartlar görünür kalıyor, açma ve silme işlemleri devre dışı. Dokunma anında da güncel silme durumu kontrol ediliyor. SM-T500 üzerinde 3/3 cihaz testi ve 415 birim testi başarılı. İlk koşuda yeni testin ekran boyutu sağlayıcısı eksikti, test kurulumu düzeltildikten sonra üçü de geçti. Gerçek silme işlemi bu arayüz testinde çalıştırılmadı.

6 Kasım Asistan geçmişi detay silme kontrolü: Silme kaydı, detay okunmadan önce ve yanıt geldikten sonra kontrol ediliyor. Önceden silme işaretli kayıt için okuma yapılmıyor; okuma sırasında silme başlarsa gelen detay gösterilmiyor. 416 Android birim testi ve debug APK derlemesi başarılı. Canlı Firestore cihaz senaryosu açık.

6 Kasım kayıtlı sohbet açılışında silme kontrolü: Asistan sohbet ekranı da detay ekranıyla aynı silme kontrolünü kullanıyor. Silme işaretli kayıt açılmıyor ve okuma sırasında silme başlarsa dönen kayıt uygulanmıyor. 416 Android birim testi ve debug APK derlemesi başarılı. Doğrudan açılışın cihaz doğrulaması açık.

6 Kasım geçmiş listesi silme görünürlüğü: Yerel silme isteği kaydedilince liste yeniden okunuyor; silme işaretli sohbetler görünür listeden ve yükleme kuyruğundan dışlanıyor. Yerel satır sunucu onayı için korunuyor. 416 Android birim testi ve SM-T500 üzerinde 4/4 izole Room cihaz testi geçti. Canlı Firestore silme onayı bu testin dışında.

6 Kasım geçmiş listesi eşzamanlı okumaları: Yeni liste okuması önceki okumayı iptal ediyor. İptal edilen veya önceki silme dönemine ait sonuç listeye ya da hata durumuna uygulanmıyor. 416 Android birim testi ve debug APK derlemesi başarılı. Gecikmeli eşzamanlı okumanın cihaz doğrulaması açık.

6 Kasım Asistan geçmişi senkronizasyon uygulaması: Firestore sonucu Room'a işlenemezse yeniden deneme uyarısı gösteriliyor. Kapatılmış dinleyicinin gecikmiş sonucu yeni durumu veya hesap boşluk doğrulamasını değiştiremiyor. 416 Android birim testi ve debug APK derlemesi başarılı. Firebase ile yerel yazma hatasının birleşik cihaz senaryosu açık.

6 Kasım Asistan geçmişi bozuk sunucu kaydı: Sunucu görüntüsündeki bir sohbet çözümlenemezse liste kısmen uygulanmıyor, yerel geçmiş korunuyor ve senkronizasyon uyarısı gösteriliyor. 416 Android birim testi geçti ve debug APK üretildi. Bozuk belgeyle Firestore entegrasyon testi açık.

6 Kasım toplu geçmiş silme: Tüm geçmiş silme onayı aynı hesabın bekleyen tekil silme isteklerini de tamamlıyor. Tekil silme işaretleri eski verinin dönmesini engellemek için korunuyor. Diğer hesabın kuyruğu etkilenmiyor. 416 Android birim testi ve SM-T500 üzerinde 4/4 izole Room testi geçti. Canlı Firestore toplu silme doğrulaması açık.

6 Kasım sohbet kimliği ve hesap ayrımı: Yerel Room kimliği başka hesaba aitse kaydetme açıkça başarısız oluyor ve uzak yükleme başlamıyor. Mevcut kayıt korunuyor. 416 Android birim testi ve SM-T500 üzerinde 5/5 izole Room testi geçti. Şema aynı sohbet kimliğinin iki hesapta eşzamanlı saklanmasını henüz desteklemiyor.

6 Kasım Asistan geçmişi yükleme ve hesap değişimi: Firestore yazısı başlatılmadan hemen önce işlem iptali ve kayıt sahibinin güncel hesapla eşleşmesi kontrol ediliyor. Onaydan sonraki sahiplik kontrolü de devam ediyor. 416 Android birim testi ve debug APK derlemesi başarılı. Canlı hesap geçişi senaryosu açık.

6 Kasım geçmiş silme ve hesap geçişi: Tekil veya toplu Firestore silmesi öncesinde, toplu işlemde her grup öncesinde ve yerel onay işlemi öncesinde aktif hesap ve iptal durumu kontrol ediliyor. 416 Android birim testi ve debug APK derlemesi başarılı. Canlı Firestore'da gruplar arasında hesap değişimi doğrulaması açık.

6 Kasım geçmiş silme eski yeniden deneme: Önceden kuyruğa yazılan silme başka ekranda tamamlandıysa eski Tekrar dene işlemi yeni silme isteği oluşturmuyor. Kuyruğa ilk yazma başarısızsa yeniden denenebiliyor. 416 Android birim testi ve debug APK derlemesi başarılı. İki ekranlı uçtan uca senaryo açık.

6 Kasım eski toplu silme yeniden deneme cihaz testi: SM-T500 Android 12 üzerinde izole Room veritabanında toplu silme tamamlandı, yeni sohbet eklendi ve eski istek yeniden denendi. İkinci silme başlamadı ve yeni sohbet görünür kaldı. 6/6 cihaz testi ve 416 Android birim testi geçti. Canlı Firestore çağrısı bu testin kapsamında değil.

6 Kasım uzun sohbet detayı: Geçmiş detay ekranı tüm mesajları açılışta oluşturmak yerine LazyColumn kullanıyor. Başlık Sohbet detayı olarak düzeltildi ve Türkçe tarih biçimi korundu. 416 Android birim testi ve debug APK derlemesi başarılı. Uzun kayıtla cihaz kaydırma ve performans ölçümü açık.

6 Kasım uzun sohbet detayı cihaz testi: SM-T500 Android 12 üzerinde 200 sentetik mesaj ve yüzde 200 yazıyla başlık ve şehir görünür, son mesaj açılışta görünüm dışında, kaydırınca erişilebilir ve başa dönüş çalışıyor. 4/4 izole cihaz testi ve 416 birim testi geçti. Kare süresi ve bellek ölçümü açık.

6 Kasım Asistan geçmişi özet sorgusu: Geçmiş listesi ve Profil istatistikleri Room'dan yalnızca görünür sohbetlerin özet alanlarını alıyor. Mesaj dizisi liste açılışında okunmuyor. 200 mesajlı kayıtla özet ve detay ayrı doğrulandı. 416 Android birim testi ve SM-T500 üzerinde 7/7 izole Room testi geçti. Bellek ve süre ölçümü açık.

6 Kasım geçmiş senkronizasyonu yerel karşılaştırma: Room, sunucu listesinde eksik olabilecek onaylı kayıtların yalnızca kimliklerini okuyor. Bekleyen, güncellenmiş veya eski şemadan gelen onaysız kayıtların korunması devam ediyor. 416 Android birim testi ve SM-T500 üzerinde 6/6 izole veritabanı testi geçti. Canlı Firestore ve performans ölçümü açık.

6 Kasım toplu geçmiş silme yerel performansı: Room, sohbet içeriklerini açmadan silme işaretlerini tek SQL komutuyla oluşturuyor. Hesap ayrımı, tamamlanan işaretlerin korunması ve bekleyen tekil isteklerin kapanması doğrulandı. 416 Android birim testi ve SM-T500 üzerinde 7/7 izole Room testi geçti. Büyük geçmişle süre ölçümü açık.

6 Kasım sunucu geçmişi toplu silme işaretleri: Her Firestore silme grubu için yerel işaretler tek Room işlemiyle yazılıyor. Önceden bekleyen tekil silme durumu korunuyor ve yalnız sunucuda bulunan sohbetin işareti de doğru hesaba yazılıyor. 416 Android birim testi ve SM-T500 üzerinde 7/7 izole Room testi geçti. Canlı Firestore ve süre ölçümü açık.

6 Kasım sohbet sürüm sorgusu: Room, kayıt çakışması ve senkronizasyon sürüm kararlarında yalnızca hesap, güncelleme zamanı ve bekleyen yükleme alanlarını okuyor. Mesaj dizisi bu karşılaştırmada açılmıyor. 416 Android birim testi ve SM-T500 üzerinde 13/13 izole veritabanı testi geçti. Süre ve bellek ölçümü açık.

6 Kasım sohbet kaydı tarih ve sürüm okuması: Yeniden kaydetme eski mesaj dizisini açmadan oluşturulma tarihi ve güncelleme sürümünü okuyor. Yerel kayıt öncesi aktif hesap tekrar kontrol ediliyor. 200 mesajlı kayıtla tarih ve sürüm sorgusu doğrulandı. 416 birim testi ve SM-T500 üzerinde 7/7 izole Room testi geçti. Uçtan uca kayıt süresi ölçümü açık.

6 Kasım sohbet sürümü ve yerel kayıt atomikliği: Oluşturulma tarihinin ve sürümün okunması ile yeni kaydın yazılması aynı Room işlemi içinde. Firestore yüklemesi yerel işlem tamamlandıktan sonra başlıyor. 416 Android birim testi ve debug APK derlemesi başarılı. Eşzamanlı kayıt ve senkronizasyonun cihaz doğrulaması açık.

6 Kasım eşzamanlı yerel sohbet kaydı cihaz testi: Sürüm hesaplama ve yazma tek Room DAO işlemi olarak test edildi. Aynı başlangıç sürümüyle eşzamanlı iki kayıt 201 ve 202 sürümlerini aldı, oluşturulma tarihi korundu ve son sürüm saklandı. 416 birim testi ve SM-T500 üzerinde 8/8 izole Room testi geçti. Cihazlar arası canlı Firestore yarışı açık.

6 Kasım Asistan geçmişi yükleme kuyruğu: Room kuyruk sorgusu yalnızca sıralı sohbet kimliklerini döndürüyor. Her sohbetin mesaj dizisi yükleme sırası geldiğinde bir kez okunuyor. Sıralama, silme işaretleri ve hesap ayrımı doğrulandı. 416 Android birim testi ve SM-T500 üzerinde 14/14 izole veritabanı testi geçti. Canlı yükleme ve bellek ölçümü açık.

6 Kasım sohbet sürüm üst sınırı: Sürüm Long.MAX_VALUE değerindeyse güncelleme reddediliyor ve mevcut kayıt korunuyor. Sayısal taşma daha eski bir sürümün yazılmasına neden olmuyor. 416 Android birim testi ve SM-T500 üzerinde 9/9 izole Room testi geçti.

6 Kasım Asistan hata ayıklama günlükleri: Hesap kimliği, şehir adı, mesaj uzunluğu ve seyahat okumasının ham hata ayrıntıları kaldırıldı. Debug istek kimliği ve hata aşaması korunuyor. 416 Android birim testi ve debug APK derlemesi başarılı. Daha geniş uygulama günlük denetimi açık.

6 Kasım Android günlük denetimi: Bildirim, tema, seyahat, hava ve ağ günlüklerindeki hesap kimlikleri, şehir adı ve seçili ham hata ayrıntıları kaldırıldı. Olay ve yeniden deneme bilgileri korunuyor. 416 Android birim testi ve debug APK derlemesi başarılı. Çalışma zamanı logcat ve servis günlükleri doğrulaması açık.

6 Kasım konum taşıyan ağ günlükleri: Open-Meteo istek ve yanıt dökümü ile OSRM rota adresi günlüğü kaldırıldı. Konum sorgu parametreleri ve rota yolundaki koordinatlar bu istemcilerin HTTP günlüklerine yazılmıyor. 416 Android birim testi ve debug APK derlemesi başarılı. Çalışma zamanı Logcat doğrulaması açık.

6 Kasım hava isteği yeniden deneme: Ara 5xx yanıtları bekleme öncesinde kapatılıyor ve iptal edilen istek yeni deneme başlatmıyor. 429 doğrudan dönüyor. Canlı ağ kullanmayan sentetik OkHttp testleri dahil 418 Android birim testi ve debug APK derlemesi başarılı.

6 Kasım hava isteği TLS ve protokol hataları: TLS el sıkışması, uç kimliği doğrulaması ve protokol hataları otomatik yeniden denenmiyor. Sentetik OkHttp testi üç hatanın ilk denemede değişmeden iletildiğini doğruladı. 419 Android birim testi ve debug APK derlemesi başarılı.

6 Kasım hava ekranı yenileme: Son şehir seçimi hesapla eşleşmek zorunda. Hesap değişiminde veya şehir kaldırıldığında seçim sıfırlanıyor ve bekleyen istek iptal ediliyor. Elle yenileme 20 saniye ile sınırlı. Hata durumunda mevcut hava verisi korunuyor, veri yoksa yenileme hatası gösteriliyor. 419 Android birim testi ve debug APK derlemesi başarılı. Hesap/şehir değişimi sırasında yenileme ve bağlantı kesintisi senaryoları gerçek cihaz doğrulamasına açık.

6 Kasım hava ekranı ilk yükleme ve yenileme: İki işlem aynı istek ve hata akışını kullanıyor. Önbellekten gösterilen tahmin ağ zaman aşımında korunuyor. İptal edilmiş veya artık etkin hesaba/şehre ait olmayan istek hata ekranı açmıyor. Ham ağ istisnası günlükten kaldırıldı. 419 Android birim testi ve debug APK derlemesi başarılı. SM-T500 üzerinde 6 izole geç yanıt testi geçti. Ekranda şehir değiştirirken ve bağlantı kesilirken yenilemenin uçtan uca doğrulaması açık.

6 Kasım hava ekranı bağlantı ve şehir geçişi: Çevrimdışıyken Tekrar dene devre dışı, bağlantı dönünce etkin, istek sürerken ilerleme göstergeli. Hava ekranındaki eski ve yeni içerikleri bir saniye üst üste tutan geçiş kaldırıldı. 419 Android birim testi, debug APK ve SM-T500 üzerinde 7/7 hedefli test başarılı. Cihaz testleri kontrollü bağlantı durumu ve geç yanıtı kapsıyor. Canlı bağlantıyı keserek şehir seçimi ve yenilemeyi birlikte doğrulama açık.

6 Kasım çevrimdışı şehir seçimi: Hava hatası ekranı şehir seçiciyi açabiliyor. Arama yapılmadığında cihazda kayıtlı şehirler listeleniyor ve internet gerektirmeden seçilebiliyor. Aynı şehir adı satırda iki kez yazılmıyor. 419 Android birim testi, debug APK ve SM-T500 üzerinde 2/2 hedefli Compose testi başarılı. Test çevrimdışı durumu simüle ediyor. Gerçek bağlantı kesintisinde önbellekteki tahminin gösterilmesi uçtan uca doğrulamaya açık.

6 Kasım önbellekteki hava verisi: Bağlantı yokken çevrimdışı veri uyarısı, bağlantı varken eski önbellek uyarısı gösteriliyor. Son güncelleme tarihi ve saati seçili şehrin saat dilimine göre yazılıyor. SM-T500 üzerinde 7/7 hedefli test geçti. Yeni izole Room testi, başarısız ağ yenilemesinde seçili şehrin önbelleğinin korunduğunu doğruluyor. 419 birim testi ve debug APK derlemesi başarılı. Gerçek ağ kesintisiyle tam ekran doğrulaması açık.

6 Kasım hava kartı çökmesi ve önbellek uyarısı: Gün doğumu veya batımı eksikse hava kartı görsel hesaplarında varsayılan saatleri kullanıyor. Elle yenileme başarısız olduğunda 15 dakikadan yeni tahmin de önbellek olarak işaretleniyor. İstanbul saat diliminde gün değişimi ve yeni veri geldiğinde uyarının kalkması Compose ekranında doğrulandı. SM-T500 üzerinde 10/10 hedefli test, 419 birim testi ve debug APK derlemesi başarılı. Gerçek ağ kesintisiyle uçtan uca doğrulama açık.

6 Kasım Android bağlantı izlemesi: Hava ve seyahat ekranları etkin varsayılan ağın doğrulanmış internet erişimini takip ediyor. Ağ doğrulaması değiştiğinde durum yeniden okunuyor. Android 6 için genel ağ bildirimi uyumluluğu korunuyor. 419 Android birim testi, debug APK ve SM-T500 üzerinde 11/11 hedefli test başarılı. Ağ izleyicisinin ilk durumu tabletin Android bağlantı bilgisiyle karşılaştırıldı. Wi-Fi kesilip geri açılırken tam ekran akışı ve Android 6 cihaz doğrulaması açık.

6 Kasım gerçek Wi-Fi kesintisi: İlk SM-T500 denemesinde Android Wi-Fi bağlantısı kesilmesine rağmen izleyici çevrimdışı olayını kaçırdı. Varsayılan ağın kayıp ve yetenek değişiklikleri artık geri çağrının taşıdığı durumla işleniyor. Wi-Fi kapatılıp geri açıldığında aynı gözlemci çevrimiçi, çevrimdışı ve tekrar çevrimiçi durumlarını sırayla doğruladı. Test Wi-Fi ayarını geri yükledi ve yalnızca testWifiToggle parametresiyle çalışıyor. Hava ekranı Compose testleri dahil SM-T500 üzerinde 5/5 hedefli test ve debug APK derlemesi başarılı. Gerçek bağlantı olayını ana hava ekranı ve seyahat akışına kadar tek senaryoda izleme ile Android 6 cihaz doğrulaması açık.

6 Kasım gerçek Wi-Fi kesintisinde hava ekranı: Yerel test tahmini ve gerçek ağ izleyicisiyle SM-T500 üzerinde Wi-Fi kesildiğinde çevrimdışı uyarısı göründü, şehir kartı görünür kaldı ve Wi-Fi dönünce uyarı kalktı. Şehir başlığı Türkçe büyük harf kurallarını kullanıyor ve İZMİR olarak doğrulandı. İlk test süreci istisna kaydı olmadan kesildi, tekrar koşusunda 5/5 hedefli test geçti ve Wi-Fi yeniden bağlandı. Seyahat akışının gerçek kesinti testi ve Android 6 doğrulaması açık.

6 Kasım seyahat eşitleme paneli: Bağlantı kesilince devam eden bir deneme olsa bile panel Bağlantı bekleniyor durumunu gösteriyor. Gerçek Wi-Fi kesintisinde yerel test verisiyle bekleyen yükleme ve silme sayaçlarının korunduğu ve bağlantı dönünce işlem bitmişse yeniden denemenin açıldığı doğrulandı. SM-T500 üzerinde 5/5 hedefli test geçti, Wi-Fi geri yüklendi. Gerçek hesabın kayıt ve silme kuyruğunun uzak uçla eşitlenmesi ve Android 6 cihaz testi açık.

6 Kasım seyahat kuyruğunun bağlantı dönüşü: Bağlantı geldiğinde çalışan kayıt veya silme denemesi varsa ilgili kuyruk deneme bitince yeniden taranıyor. Kuyruklar birbirinden bağımsız. Bağlantının tekrar kesilmesi veya oturumun değişmesi bekleyen yeniden denemeyi iptal ediyor. 421 Android birim testi ve debug APK derlemesi başarılı. Gerçek hesabın Firebase kuyruğuyla uçtan uca eşitlemesi açık.

6 Kasım seyahat yükleme kuyruğunda kayıt bazlı hata: Bir yükleme hata verir veya zaman aşımına uğrarsa yerel kayıt beklemede kalıyor ve sonraki kayıt deneniyor. Oturum iptali kuyruğu durduruyor. 423 Android birim testi ve debug APK derlemesi başarılı. Firebase üzerinden gerçek hesapla uçtan uca eşitleme açık.

6 Kasım seyahat silme kuyruğu: Aynı silme isteği tekrar geldiğinde tamamlanmış işaret korunuyor ve uzak silme yeniden çağrılmıyor. Bekleyen istek yeniden denenebiliyor. 423 Android birim testi, debug APK ve SM-T500 üzerinde 5 izole Room testi başarılı. Canlı Firebase üzerinde silme ve eşitleme doğrulaması açık.

6 Kasım alt sekme gezinmesi: Açık ana sekmeye tekrar dokunmak yeni gezinme işlemi başlatmıyor. Belirli bir seyahat veya sohbet argümanı taşıyan girişlerin mevcut davranışı korunuyor. 423 Android birim testi ve debug APK derlemesi başarılı. İlk Takvim geçişindeki katmanlaşma ve tüm ekran geçişlerinin cihaz denetimi açık.

6 Kasım ilk hava yüklemesi: Otomatik konum modunda kayıtlı şehir için tahmin isteği GPS ve adres çözümünü beklemiyor. Konum bulunamazsa kayıtlı şehir korunuyor, farklı konum bulunursa tahmin o konuma geçiyor. 425 Android birim testi ve debug APK derlemesi başarılı. Videodaki ilk açılış belirtisinin bu gecikmeden kaynaklandığı ve tablette sekme değiştirmeden düzeldiği henüz doğrulanmadı.

6 Kasım ilk hava açılışı tablet doğrulaması: Güncel debug APK veriler korunarak SM-T500 Android 12 cihazına yüklendi. Uygulama zorla durdurulup sekmelere dokunmadan başlatıldığında bağlantı açıkken tahmin ve saatlik içerik görüntülendi. Wi-Fi kapalı soğuk açılışta ilk kontrolde tahmin henüz görünmedi, sonraki kontrolde önbellekteki tahmin ve çevrimdışı uyarısı göründü. Wi-Fi ayarı geri açıldı. Mevcut hesap ve kayıtlı veri koşullarında bildirilen takılma yeniden oluşmadı. Şehir veya önbellek bulunmayan durum, diğer cihazlar ve Takvim geçişi açık.

6 Kasım Takvim ilk geçişi: Seyahat listesi yüklenirken gerçek takvimin yanında ikinci takvim ve özet iskeleti çiziliyordu. Liste iskeleti listeyle sınırlandı, yaklaşan seyahat kartı takvimin altına alındı. 425 Android birim testi ve debug APK başarılı. Güncel APK ile SM-T500 üzerinde ilk Takvim dokunuşu ve Hava’dan Takvim’e dönüşte tek Seyahat Planlayıcı başlığı doğrulandı. Geçişin ilk karelerinin görsel doğrulaması ile boş ve dolu veri karşılaştırması açık.

6 Kasım Takvim yerleşim sıçraması: Seyahat yükleme, hata ve eşitleme panelleri takvim şeridinin üstünden seyahat listesinin başına taşındı. Böylece panel görünüp kaybolduğunda takvim şeridini doğrudan itmez. 425 Android birim testi, debug APK ve SM-T500 üzerinde 3 hedefli durum paneli erişilebilirlik testi başarılı. Tam ekranın geçiş kareleri ve kayıtlı seyahat bulunan/bulunmayan durumların görsel karşılaştırması açık.

6 Kasım ana sekmelerde üst üste çizim: Hava, Takvim, Asistan ve Profil arasındaki ortak NavHost geçişinde eski ve yeni ekranı aynı anda çizen saydamlık animasyonu kaldırıldı. Alt ekranlarda mevcut geçiş kullanılıyor. SM-T500 cihazındaki izole NavHost testi Hava–Takvim gidiş ve dönüşünde ilk 64 ms içinde önceki içeriğin kaldırıldığını doğruladı. 425 Android birim testi, 3 hedefli cihaz testi ve debug APK başarılı. Gerçek tam ekran geçiş kaydı ve diğer gezinme yüzeylerinin görsel denetimi açık.

6 Kasım hızlı çift dokunuş: Hava, Takvim, Asistan ve geçmişi, Profil ve Ayarlar içindeki ilgili alt ekran geçişleri yalnız kaynak gezinme girdisi hâlâ etkinse çalışıyor. Arkada kalan ekrandan gelen ikinci olay ayrıntıyı yeniden açmıyor. SM-T500 üzerinde rota testi geç gelen ikinci isteği, seyahat kimliğinin korunmasını ve tek geri dönüşü doğruladı. 425 Android birim testi, 3 hedefli cihaz testi ve debug APK başarılı. Diğer etkileşimler ve gerçek ekranlarda hızlı dokunuş turu açık.

6 Kasım çift Geri dokunuşu: Ekran içi Geri işlemi yalnız o gezinme girdisi hâlâ etkinse çalışıyor. Kapanan ekrandan gelen ikinci olay bir önceki ekranı atlamıyor. SM-T500 üzerinde iki ardışık geri çağrısında kaynak ekranın korunduğu doğrulandı. 425 Android birim testi, 3 hedefli gezinme cihaz testi ve debug APK başarılı. Sistem geri hareketi ve gerçek ekranlardaki hızlı dokunuş denetimi açık.

6 Kasım Takvim Geri davranışı: Tablet düzeninde açık seyahat rehberi, sistem Geri veya başlık Geri düğmesiyle önce kapanıyor. Rehber oturum değişiminde sıfırlanıyor. SM-T500 üzerinde izole düzenleyici testi gerçek Android Geri tuşunun pencereyi kapattığını, alttaki ekranı koruduğunu ve düzenleyicinin yeniden açılabildiğini doğruladı. 425 Android birim testi, 3 cihaz testi ve debug APK başarılı. Tablet rehberinin gerçek Takvim ekranında doğrulaması ve telefon düzenindeki satır içi rehber açık.

9 Kasım Takvim rehberi: Telefon ve tablet aynı rehber seçimini kullanıyor. Sistem ve başlık Geri düğmeleri açık rehberi önce kapatıyor. Tarih, filtre veya hesap değiştiğinde açık seçim sıfırlanıyor. Tablet düğmesi açma ve kapatma durumunu ayrı gösteriyor. 425 Android birim testi ve debug APK başarılı. Telefon ve tablette gerçek Geri hareketi doğrulaması açık.

9 Kasım seyahat rehberi Geri testi: Takvim’in kullandığı ortak Geri kontrolü SM-T500 üzerinde izole Compose ekranında test edildi. Android Geri tuşu ve ekran düğmesi açık rehberi kapatırken Takvim açık kaldı. Rehber kapalıyken sonraki sistem Geri normal gezinmeye döndü. 425 birim testi, 4/4 cihaz testi ve debug APK başarılı. Gerçek Takvim ekranında telefon ve tablet yerleşimlerinin uçtan uca doğrulaması açık.

9 Kasım bildirim listesi geçişi: Ayrıntı ve Hava yedek hedefi yalnız bildirim listesi hâlâ etkinse açılıyor. İzole NavHost testi aynı hedef türüne ait geç ikinci isteğin ilk rota kimliğini değiştirmediğini doğruladı. 425 birim testi, SM-T500 üzerinde 4 gezinme testi ve debug APK başarılı. Gerçek bildirim listesinden hızlı dokunuş ve sistem tepsisi doğrulaması açık.

9 Kasım bildirim okundu sırası: Liste etkinse ve açma işlemi kabul edildiyse bildirim okundu işaretleniyor. Ayrıntısız bildirimler etkin listede okunabiliyor. Arkada kalan listeden gelen olay okundu durumunu değiştirmiyor. 425 Android birim testi ve debug APK başarılı. Gerçek bildirim listesinde ardışık dokunuş ve sayaç doğrulaması açık.

9 Kasım bildirim sayacı: Kabul edilen açma ve okundu güncellemesi ortak akışta. SM-T500 izole Room testinde ilk bildirim okundu, reddedilen ikinci bildirim okunmamış kaldı ve sayaç 2’den 1’e indi. 425 birim testi, 3 cihaz testi ve debug APK başarılı. Gerçek listede dokunuş ve sistem tepsisi doğrulaması açık.

9 Kasım sistem bildirim tepsisi: SM-T500 Android 12 üzerinde tepsi açıldı ancak geçici bildirimin satırı iki ayrı otomasyon denemesinde bulunup tıklanamadı. Mevcut PendingIntent teslim testi korundu. Gerçek tepsi dokunuşuyla ilk ve tekrar açılış ile uygulama içi hedefin doğrulanması açık.

9 Kasım bildirim okundu hesap kapsamı: Kabul edilen açma işlemi bildirim kimliğini ve sahibini birlikte taşıyor. Hesap değişirse eski bildirimin okundu işlemi yeni hesaba uygulanmıyor. 425 birim testi, SM-T500 üzerinde 3 izole bildirim testi ve debug APK başarılı. Gerçek hesap geçişi ve tepsi dokunuşu açık. Sunucu dağıtımı kullanıcı isteğiyle sonraya bırakıldı.

9 Kasım tekil bildirim işlemleri: Silme ve okundu durumunu değiştirme, dokunulan bildirimin sahibiyle birlikte kuyruğa alınıyor. Kilit beklemesinden sonra etkin hesap yeniden denetleniyor. 425 birim testi, SM-T500 üzerinde 3 mevcut izole bildirim testi ve debug APK başarılı. Gerçek A/B hesap değişimi ve toplu seçim akışı açık.

9 Kasım toplu bildirim işlemleri: Seçilenleri silme ve okundu işaretleme, ekrandaki hesap ve seçim anlık görüntüsüyle çalışıyor. Tümünü sil onayı hesap değişiminde kapanıyor ve eski onay yeni hesaba uygulanmıyor. 425 birim testi, SM-T500 üzerinde 3 mevcut izole bildirim testi ve debug APK başarılı. Gerçek A/B hesap geçişinde toplu işlem ve sayaç doğrulaması açık.

9 Kasım bildirim seçimi: Liste güncellendiğinde artık görünmeyen bildirimler seçimden çıkarılıyor. Tümünü seç, görünür kimlikleri seçili kimliklerle karşılaştırıyor. Son seçim kalkınca seçim modu kapanıyor. Yeni regresyon dahil 426 Android birim testi ve debug APK başarılı. Fiziksel cihazda filtre ve toplu seçim akışı açık.

9 Kasım bildirim filtresi: Etkin filtre tekrar seçildiğinde mevcut seçim korunuyor. Seçim boşken liste yenilemesi ek kimlik taraması yapmıyor. 426 Android birim testi ve debug APK başarılı. Filtre ve toplu seçim davranışının gerçek cihaz doğrulaması açık.

9 Kasım bildirim seçim düğmesi: Tüm görünür satırlar seçildiğinde simge ve ekran okuyucu etiketi Seçimi kaldır olarak değişiyor. Eski hesap görünümünden gelen toplu seçim dokunuşu yeni hesaba uygulanmıyor. 426 Android birim testi ve debug APK başarılı. TalkBack ve gerçek cihazda toplu seçim doğrulaması açık.

9 Kasım bildirim seçim düğmesi cihaz testi: Ortak düğme bileşeni için Tümünü seç ve Seçimi kaldır erişilebilirlik etiketi ile seçim değişimini kontrol eden Compose testi eklendi. 426 Android birim testi ve debug APK başarılı. SM-T500 ekranı kapalı ve kilitli olduğu için yeni cihaz testi arayüze erişemedi. Cihaz doğrulaması açık.

9 Kasım bildirim seçim düğmesi tekrar testi: Tablet kilidi açıldıktan sonra SM-T500 Android 12 üzerinde izole Compose testi 1/1 geçti. Tümünü seç ve Seçimi kaldır etiketleri ile seçimin iki yönde değişmesi doğrulandı. Tam bildirim listesi ve TalkBack turu açık.

9 Kasım bildirim satırı erişilebilirliği: Seçim modunda satır hem seçili hem okundu durumunu erişilebilirlik ağacına veriyor. Seçme ve seçimi kaldırma eylemleri etiketlendi. 426 birim testi, SM-T500 üzerinde 1 hedefli Compose testi ve debug APK başarılı. Tam listeyle sesli TalkBack turu açık.

9 Kasım bildirim filtreleri: Etkin filtre seçili semantiğini ve temanın vurgu üstü metin rengini kullanıyor. SM-T500 Compose testi Tümü ve Okunmamış arasında seçili durumunun doğru taşındığını doğruladı. 426 Android birim testi, 1 hedefli cihaz testi ve debug APK başarılı. Sesli TalkBack turu açık.

9 Kasım bildirim merkezi boş durumları: Gerçek boş kutu ve sonuçsuz filtre ayrı metin gösteriyor. Filtreyi temizleme düğmesi yalnızca sonuçsuz filtrede var. Liste ve toplu seçim aynı filtreli veriyi kullanıyor. 426 birim testi, SM-T500 üzerinde 1 hedefli Compose testi ve debug APK başarılı. Tam liste ve TalkBack doğrulaması açık.

9 Kasım bildirim yükleme hatası: Room okuma hatası boş kutu yerine yeniden denenebilir hata ekranı gösteriyor. Yeniden deneme etkin hesapla sınırlı. 426 Android birim testi ve debug APK başarılı. Hata enjeksiyonuyla cihaz doğrulaması açık.

9 Kasım bildirim okuma regresyonu: Akış hatası, başarılı boş liste ve iptal ayrı işleniyor. Yapay okuma hatası sonrası yeni okumada bildirim alındığı ve iptalin hata olarak sunulmadığı doğrulandı. 428 Android birim testi ve debug APK başarılı. Hata ekranından gerçek dokunuşla yeniden deneme cihazda açık.

9 Kasım bildirim hata ekranı: SM-T500 üzerinde 1 hedefli Compose testi geçti. Tekrar dene bir kez çağrıldı ve simüle edilen başarılı okumadan sonra hata görünümü boş kutu görünümüne geçti. Debug APK derlendi. Gerçek Room hatasının tam bildirim ekranından uçtan uca doğrulaması açık.

9 Kasım bildirim Room yeniden okuma: SM-T500 üzerinde yapay SQLite okuma hatasının hata sonucu olarak geldiği ve sonraki okumada yalnız doğru hesabın kayıtlı bildiriminin Room veritabanından döndüğü doğrulandı. 428 birim testi ve 4 cihaz testi başarılı. Tam bildirim ekranından birleşik hata/yeniden deneme akışı açık.

9 Kasım bildirim hata ve yeniden deneme birleşik testi: SM-T500 üzerinde ilk okuma SQLite hatasıyla simüle edildi. Tekrar dene düğmesine tek dokunuş sonrasında kayıt izole Room veritabanından alındı ve gerçek bildirim satırı bileşeninde göründü. 1/1 hedefli cihaz testi başarılı. Tam Activity ve gerçek hesapla doğrulama açık.

9 Kasım tam Bildirim Merkezi cihaz kontrolü: SM-T500 üzerinde uygulama paketi bulunmadığı için güncel debug APK kuruldu ve uygulama açıldı. Giriş ekranı görüldü. Gerçek Bildirim Merkezi ve filtre doğrulaması test hesabıyla oturum açılmasını bekliyor.

9 Kasım gerçek Bildirim Merkezi: Test hesabıyla oturum açıldıktan sonra tahmin başarıyla yüklenmediğinde Hava ekranında Bildirimler düğmesinin eksik olduğu görüldü. Yükleme, boş şehir ve hata durumlarına bildirim düğmesi eklendi. SM-T500 üzerinde gerçek uygulamada düğme merkezi açtı. Tümü ve Okunmamış filtrelerinin Android erişilebilirlik ağacında işaretli duruma geçtiği doğrulandı. 428 birim testi ve debug APK başarılı. Dolu liste, sesli TalkBack ve sistem tepsisi açık.

9 Kasım Bildirim Merkezi sıcak bağlantısı: havamania://app/notifications açık Activity’ye ulaştığında etkin oturum ve gezinme hazırsa merkezi açıyor. Merkez zaten açıksa ikinci kayıt eklenmiyor. SM-T500 üzerinde iki bağlantı teslimi ve tek Geri ile doğrulandı. 428 Android birim testi ve debug APK başarılı. Sistem tepsisindeki sahipli bildirimle uçtan uca test açık.

9 Kasım sistem bildirimi teslim testi: İlk doğrudan cihaz koşusunda ikinci bildirim notify dönüşünden hemen sonra etkin listede görünmedi. Test artık Android yayınının etkin listeye yansımasını en çok beş saniye bekliyor. Test APK derlendi. Gerçek tepsi satırına dokunma ve uygulama içi hedef doğrulaması açık.
Güncellenen teslim testi SM-T500 üzerinde üç ardışık koşuda 3/3 geçti.

9 Kasım tepsi dokunuşu tekrar denemesi: Android etkin listede bildirimin yayımlandığı doğrulandı. SM-T500 ekranı açık ve kilitsiz olmasına rağmen otomasyon bildirim satırını panelin erişilebilirlik ağacında bulamadı. Başarısız deneme kodu kaldırıldı, etkin listeyi bekleyen mevcut teslim testi korundu. Fiziksel tepsi dokunuşu açık.

9 Kasım bekleyen Bildirim Merkezi bağlantısı: İstek hesap kimliği ve bildirim oturumu sürümüyle sınırlanıyor. A hesabına geri dönülse bile önceki oturumun bekleyen bağlantısı geçersiz. Hesap silme engeli de gezinmeden önce yeniden kontrol ediliyor. 429 birim testi ve debug APK başarılı. Gerçek A/B hesap geçişi cihazda açık.

9 Kasım Bildirim Merkezi soğuk bağlantısı: İlk ve sıcak açılış aynı oturum kontrolünden geçiyor. Bekleyen bağlantı Activity yeniden oluşturulurken ViewModel içinde tutuluyor ve eski Intent tekrar işlenmiyor. SM-T500 üzerinde gerçek soğuk başlangıçta Bildirim Merkezi açıldı, tek Geri ana ekrana döndü. 429 birim testi ve debug APK başarılı. Sistem tepsisi dokunuşu açık.

9 Kasım bildirim bağlantısı Activity testi: SM-T500 üzerinde bekleyen doğrudan Bildirim Merkezi bağlantısı yeniden oluşturulan Activity’nin ViewModel’inde korundu. Tüketilen doğrudan bağlantı ve sahipli bildirim isteği ikinci yeniden oluşturmada geri gelmedi. Test APK derlendi ve 4/4 bildirim cihaz testi geçti. Tam uygulamada süreç ölümü ve fiziksel tepsi dokunuşu açık.

9 Kasım Bildirim Merkezi süreç ölümü: SM-T500 üzerinde bağlantıyla merkez açıldı, uygulama arka plana alındı ve süreç sonlandırıldı. Başlatıcıyla geri dönüldüğünde farklı PID ve geri yüklenen Bildirim Merkezi doğrulandı. Tek sistem Geri ana ekrana döndü. Gerçek test hesabıyla yapıldı. Sistem tepsisi dokunuşu açık.

9 Kasım hava yüklemesi: Tahmin akışı veri vermeden biterse etkin isteğin yükleme ekranı yeniden denenebilir hataya geçiyor. Eldeki başarılı tahmin korunuyor. 429 Android birim testi ve debug APK başarılı. Boş akışın hedefli cihaz doğrulaması açık.

9 Kasım Hava ilk açılış ayar hatası: Yerel şehir ayarı okunamazsa ekran yüklemede kalmak yerine hata gösteriyor. İnternet yokken de ayar yeniden okunabiliyor. Asistan tonu okuma hatası Hava başlangıç işlerini iptal etmiyor. 429 Android birim testi ve debug APK başarılı. Yerel ayar hata enjeksiyonu ve tablet doğrulaması açık.

9 Kasım Hava yerel hata arayüzü: Şehir ayarı hatası kendi başlığını gösteriyor ve internet kapalıyken yeniden denemeye izin veriyor. SM-T500 üzerinde 4/4 Hava hata testi, 429 birim testi ve debug APK başarılı. Gerçek DataStore hatasının tam açılış akışında doğrulaması açık.

9 Kasım Hava manuel şehir seçimi: Elle seçim bekleyen otomatik konum işini iptal ediyor ve konum tercihini manuel kaydediyor. Yeni birim testi iptalden sonra ulaşan konumun elle seçilmiş şehri değiştirmediğini doğruladı. 430 birim testi ve debug APK başarılı. Gerçek GPS ve şehir seçimi cihaz doğrulaması açık.

9 Kasım manuel şehir kaydı: Şehir, konum modu ve bekleyen şehir eşitleme kaydı tek DataStore yazımında saklanıyor. SM-T500 izole DataStore testi depoyu yeniden açınca seçili şehir ve Manuel modun korunduğunu, diğer hesabın Auto modunun değişmediğini doğruladı. 430 birim testi, 1 cihaz testi ve debug APK başarılı. Gerçek Hava ekranında GPS ile birlikte doğrulama açık.

9 Kasım Hava konum tercihi okuması: Şehir ve konum modu aynı DataStore anlık görüntüsünden okunuyor. İzole SM-T500 testinde ilk değer Otomatik ve şehir yok iken sonraki değer doğrudan Manuel ve Ankara oldu. 430 birim testi, 1 cihaz testi ve debug APK başarılı. Gerçek Hava ekranında GPS ile birlikte doğrulama açık.

9 Kasım Hava otomatik konum beklemesi: Kayıtlı şehir yoksa beş saniyelik şehir seçme geçişi doğrudan etkin konum aramasına bağlı. İkinci DataStore okuması kaldırıldı. Erken konum sonucu veya elle seçim bekleyen geçişi iptal ediyor. 430 Android birim testi ve debug APK başarılı. Yavaş GPS ile gerçek cihaz doğrulaması açık.

9 Kasım otomatik konum hatası: Konum sağlayıcısı hata verirse kayıtlı şehir korunuyor; kayıtlı şehir yoksa şehir seçme görünümü açılıyor. İptal ayrı işleniyor. Yapay sağlayıcı hatası regresyonu dahil 431 Android birim testi ve debug APK başarılı. Gerçek GPS hata senaryosu açık.

9 Kasım Hava soğuk açılış tekrar kontrolü: SM-T500 üzerinde güncel APK ve açık test hesabıyla, sekme değiştirmeden ilk kontrolde tahmin görünüyordu. Şehir seçici açıldı ve sistem Geri ile kapandı. Şehir tercihi değiştirilmedi. Bu hesapta kayıtlı tahmin bulunduğundan şehir bulunmayan soğuk açılış ve gerçek yavaş GPS senaryosu açık.

9 Kasım yavaş konum testi: Konum aramasına bağlı şehir seçme beklemesi aynı çözümleme akışına taşındı. Kontrollü zamanlama testi kayıtlı şehir yokken konum yanıtı beklenmeden şehir seçme seçeneğinin sunulduğunu, sonra gelen konumun yüklenebildiğini doğruladı. 432 Android birim testi ve debug APK başarılı. Gerçek yavaş GPS cihaz senaryosu açık.

9 Kasım konum zamanlayıcı regresyonları: Konum erken tamamlandığında veya arama iptal edildiğinde bekleyen şehir seçme seçeneğinin sonradan açılmadığı iki kontrollü birim testiyle doğrulandı. 434 Android birim testi ve debug APK doğrulaması başarılı. Gerçek GPS cihaz kontrolü açık.

9 Kasım otomatik konum adları: Boş adres alanları atlanıyor ve il adı Türkçe harf karşılaştırmasıyla ilçe olarak tekrarlanmıyor. Yer adı bulunamazsa Mevcut konum gösteriliyor. Yeni regresyonla 435 birim testi ve debug APK başarılı. Gerçek cihazın adres sağlayıcısıyla doğrulama açık.

9 Kasım seyahat rotası: Kayıtlı başlangıç yoksa GPS koordinatı adres çözümlemesine bağlı olmadan kullanılıyor. İptal edilen hesaplama rota sonucunu güncellemiyor ve başlangıç koordinatları debug günlüğüne yazılmıyor. 435 Android birim testi ve debug APK başarılı. Adres sağlayıcısı yanıt vermezken rota başlangıcının gerçek cihazda doğrulanması açık.

9 Kasım rota hava analizi: Rota yenilenince analiz durumu sıfırlanıyor ve önceki rotadan geciken analiz sonuçları yeni rotaya yazılmıyor. 435 Android birim testi ve debug APK derlemesi başarılı. Adres sağlayıcısı yanıt vermezken GPS ile rota başlatma ve analiz sırasında rota değiştirme senaryoları gerçek cihazda açık.

9 Kasım güzergâh hava verisi hatası: Tüm tahminler eksikse analiz tamamlanmış sayılmıyor. Mevcut rota korunuyor ve kullanıcı hava analizini aynı ekranda tekrar başlatabiliyor. 435 Android birim testi ve debug APK derlemesi başarılı. Veri kesintisi ve yeniden deneme akışının telefon ve tablette görsel kontrolü açık.

9 Kasım kısmi güzergâh tahmini: Tahmin alınabilen noktalar gösteriliyor. Herhangi bir örnek noktası eksikse telefon ve tablet yerleşimlerinde o kesimlerde riskin değerlendirilemediği belirtiliyor. 435 Android birim testi ve debug APK başarılı. Kısmi yanıtın gerçek cihazda görsel doğrulaması açık.

9 Kasım güzergâh tahmin saatleri: ETA, servisten gelen ilk ve son geçerli saat örneği arasındaysa eşleştiriliyor. Sınır dışı saatlerde en yakın örnek kullanılmıyor. Yeni regresyonla 436 Android birim testi ve debug APK derlemesi başarılı.

9 Kasım güzergâh tahmin boşluğu: Geçiş saati iki örnek arasındaysa tahmin ancak bu örnekler en fazla bir saat aralıklı olduğunda gösteriliyor. Eksik saat komşu tahminle doldurulmuyor. Yeni regresyon dahil 437 Android birim testi ve debug APK derlemesi başarılı.

9 Kasım rota örnekleme: Harita ve hava analizi ortak örnekleme kodunu kullanıyor. Parça mesafeleri her örnekleme çağrısında bir kez hesaplanıyor. Tekrarlanan koordinatların ara noktaları ve tahmini geçiş saatlerini değiştirmediği regresyonla doğrulandı. 438 Android birim testi ve debug APK derlemesi başarılı.

9 Kasım OSRM rota doğrulaması: Bozuk ara koordinatlar, geçersiz geometri ve negatif veya sonlu olmayan süre/mesafe hata olarak ele alınıyor. Geçerli koordinat sırası ve bozuk ara nokta regresyonları dahil 440 Android birim testi ve debug APK derlemesi başarılı. Tablet bağlantısı görüldü. GPS başlangıcı ve rota değişimi için cihaz doğrulaması açık.

9 Kasım rota ekranı: Rota hazır olmadan hava analizi düğmesi gösterilmiyor. Telefon ve tablet yerleşimlerinde rota hatası ve yeniden yükleme eylemi eklendi. Android birim testleri ve debug APK başarılı. SM-T500 üzerinde seyahat kimliğinin rota ve takvim hedeflerine doğru iletildiğini doğrulayan izole test geçti. Rota hatasının görsel testi, GPS başlangıcı ve analiz sırasında rota değişimi cihazda açık.

9 Kasım rota yeniden yükleme cihaz testi: SM-T500 üzerinde izole Compose testinde hata mesajı, yeniden yükleme tıklaması, yükleme boyunca analiz seçeneğinin gizlenmesi ve rota hazır olunca geri gelmesi doğrulandı. Android birim testleri ve debug APK derlemesi başarılı. GPS başlangıcı ve aktif analiz sırasında rota değişimi açık.

9 Kasım rota başlangıcı cihaz testi: SM-T500 üzerinde izole konum sağlayıcısıyla koordinatın adres sorgusu yapılmadan rota başlangıcına aktarıldığı ve konum yoksa boş sonuç döndüğü doğrulandı. Rota yeniden yükleme testi de geçti. Android birim testleri ve debug APK başarılı. Canlı GPS ve OSRM uçtan uca denemesi ile analiz sırasında rota değiştirme cihaz doğrulaması açık.

9 Kasım güzergâh analizi iptali: Rota değiştiğinde eski analiz iptal ediliyor. Eski işlem yeni analizin yükleme durumuna dokunamıyor ve uç nokta tahminleri sonuçla birlikte yayımlanıyor. Android birim testleri ve debug APK derlemesi başarılı. Kontrollü gecikmeyle analiz sırasında rota değiştirme regresyonu ve canlı cihaz doğrulaması açık.

9 Kasım rota analizi regresyonu: İptal edilen analizin tamamlanması kontrollü olarak geciktirildi. Eski analiz sonlandığında yeni analizin yükleme göstergesi açık kaldı ve yalnızca yeni analiz tamamlanınca kapandı. 441 Android birim testi ve debug APK derlemesi başarılı. Gerçek cihazda uçtan uca rota değiştirme kontrolü açık.

9 Kasım rota haritası: Yükleme veya hata durumunda önceki rota çizgisi, işaretçileri ve etiketleri temizleniyor. Ara nokta seçimi güncel rota ve listeye bağlı. İşaretçi dinleyicisi ekran değişiminde kaldırılıyor ve seçim başına kamera tek kez hareket ediyor. Android birim testleri ve debug APK derlemesi başarılı. Harita geçişi ve işaretçi etkileşiminin cihaz doğrulaması açık.

9 Kasım harita işaretçisi: Ara nokta seçimi koordinat araması yerine MapLibre işaretçi kimliğine bağlandı. Harita yeniden çizildiğinde eski eşleştirmeler temizleniyor. Android birim testleri ve debug APK başarılı. Çakışan işaretçilerin fiziksel dokunma davranışı cihazda açık.

9 Kasım güzergâh listesi: Kalkış ve varış satırları hava verisi mevcutsa ilgili ayrıntıyı açıyor. Samsung SM-T500 üzerinde aynı koordinattaki iki geçişin ve iki uç noktanın ayrı ayrı doğru seçildiği doğrulandı. Üç izole cihaz testi, Android birim testleri ve debug APK derlemesi başarılı. Haritada fiziksel işaretçi dokunma doğrulaması açık.

9 Kasım güzergâh listesi eksik tahmin: Analiz tamamlanmadan ve tamamlandığında veri eksik olan satırlar ayrı metinlerle gösteriliyor. SM-T500 cihaz testi bu geçişi doğruladı. Üç izole cihaz testi, Android birim testleri ve debug APK derlemesi başarılı. Haritadaki fiziksel dokunma doğrulaması açık.

9 Kasım güzergâh hava açıklaması: Liste ve ayrıntı kartındaki gündüz/gece metni telefonun anlık saatinden değil tahmini geçiş saatinden üretiliyor. Mevcut seyahat saat dilimi ve gündüz/gece eşikleri kullanılıyor. 442 Android birim testi, üç SM-T500 cihaz testi ve debug APK derlemesi başarılı. Fiziksel harita dokunma doğrulaması açık.

9 Kasım rota kamera hareketi: Tahmin verisi işaretçileri güncellediğinde kamera tekrar tüm rotaya uzaklaşmıyor. İlk otomatik hareket beklerken ara nokta seçilirse rota geneline dönüş atlanıyor. Android birim testleri ve debug APK derlemesi başarılı. Kamera ve işaretçi etkileşiminin cihaz doğrulaması açık. Firebase Admin anahtarı kurulumu kullanıcı isteğiyle ertelendi.

9 Kasım güzergâh ayrıntı kartı: Android geri tuşu açık kartı kapatıyor, kapatma düğmesi erişilebilirlik etiketi taşıyor ve risk metni ayrı satıra alındı. Tahmin eksikse durum açıklanıyor. Android birim testleri ve debug APK başarılı. Kartın büyük yazı ve gerçek harita etkileşimiyle cihaz doğrulaması açık.

9 Kasım güzergâh ayrıntısı büyük yazı: Kart dikey kaydırılabiliyor, uzun başlık üç satırla sınırlı. SM-T500 üzerinde 320 × 250 dp test alanında yüzde 200 yazıyla risk uyarısına kaydırma ve kartı kapatma doğrulandı. Dört cihaz testi, birim testleri ve debug APK başarılı. Canlı harita ve sistem geri tuşu uçtan uca doğrulaması açık.

9 Kasım güzergâh ayrıntısı geri tuşu: Geri işlemi doğrudan kartta ele alınıyor. SM-T500 üzerinde izole test ilk sistem geri basışının kartı kapattığını, ikincisinin üst ekrana iletildiğini doğruladı. İlk koşuda Compose arayüzü bulunamadı, tekrar koşusunda 5/5 cihaz testi geçti. Birim testleri ve debug APK başarılı. Canlı harita işaretçisi uçtan uca kontrolü açık.

9 Kasım MapLibre işaretçi cihaz testi: SM-T500 üzerinde gerçek MapLibre görünümüne yerel stil ile dokunuldu. Aynı koordinatta işaretçi yeniden çizildiğinde güncel geçiş seçildi. Üretim ekranı ve test aynı işaretçi seçim kodunu kullanıyor. Android birim testleri ve debug APK başarılı. Eşzamanlı üst üste işaretçilerin seçimi ve canlı servislerle uçtan uca rota kontrolü açık.

9 Kasım çakışan rota işaretçileri: Aynı koordinattaki kayıtlar tek dokunuşla rota sırasına göre seçime sunuluyor. Yerel MapLibre stiliyle SM-T500 cihaz testi eşzamanlı çakışan iki işaretçinin adaylarını doğruladı. Android birim testleri ve debug APK başarılı. Seçim penceresinin görsel doğrulaması ve canlı servislerle uçtan uca kontrol açık.

9 Kasım çakışan işaretçi seçim penceresi: SM-T500 üzerinde yerel MapLibre stilinde dokunuşla gerçek seçim penceresi açıldı. İkinci geçişe basıldığında pencerenin kapandığı ve ikinci kaydın seçildiği doğrulandı. Android birim testleri ve debug APK başarılı. Canlı servislerle uçtan uca rota kontrolü açık.

9 Kasım giriş sonrası Hava ekranı ve şehir araması: Videoda ilk yükleme görünümü ve sekme dönüşünde açılan şehir ekleme ekranı incelendi. Gezinme denetleyicisi ve NavHost aynı hesap anahtarıyla yenileniyor. Aynı UID için yinelenen auth bildirimi hava/arama durumunu sıfırlamıyor. Oturum değişirse açık sorgu yeniden çalışıyor. Android birim testleri ve debug APK başarılı. Gerçek girişten hemen sonra sekme değiştirmeden Hava ekranının açılması ve şehir sonuçlarının görünmesi cihazda doğrulanacak.

9 Kasım seyahat bildirimi güzergâh riski: Bildirim ekranla aynı yoğun rota örneklemesini kullanıyor. Kısmi tahmin güvenli rota olarak sunulmuyor ve mevcut tehlike uyarıları korunuyor. İki yeni regresyon dahil 444 Android birim testi ve debug APK başarılı. Arka plan bildiriminin gerçek cihaz kontrolü açık. Giriş sonrası Hava ve şehir araması cihaz doğrulaması kullanıcı isteğiyle ertelendi.

9 Kasım ortak güzergâh tahmin hesabı: Ekran ve seyahat bildirimi, rota geometrisinin kalkış ve varış koordinatlarını ve aynı ara geçiş saatlerini kullanıyor. Kısa rota regresyonu dahil 445 Android birim testi ve debug APK başarılı. Arka plan bildiriminin cihaz doğrulaması açık.

9 Kasım değişen güzergâh bildirimi: Tahmin değişse bile bildirim gövdesi güncel risk ve eksik veri özetini gösteriyor. Android birim testleri ve debug APK başarılı. Tüm tahminlerin geçici olarak alınamadığı durumda mevcut günlük döngü bekleniyor. Sınırlı yeniden deneme ve cihaz doğrulaması açık.

9 Kasım güzergâh bildirimi yeniden deneme: Rota veya hava tahmini geçici olarak alınamadığında WorkManager en fazla iki ek deneme istiyor. Rota bulunamazsa, seyahat uygun değilse veya günlük bildirim zaten gönderildiyse bu yol tetiklenmiyor. 446 Android birim testi ve debug APK başarılı. Gerçek cihazda zamanlama ve teslimat kontrolü açık.

9 Kasım ilk güzergâh bildirimi: Hazır bildirimi artık tahmin sonucu alındığında gönderiliyor ve risk özeti içeriyor. İlk bildirim ve sonraki güncellemeler aynı günlük tekrar korumasını kullanıyor. Tahmin tamamen yoksa sınırlı yeniden deneme uygulanıyor. 446 Android birim testi ve debug APK başarılı. WorkManager zamanlaması ve cihaz bildirimi açık.

9 Kasım güzergâh bildirimi teslimat kurtarma: Yarım kalan rezervasyon günlük teslimat sayılmıyor. SM-T500 üzerindeki izole Room testinde önceki süreçten kalan kayıt kurtarıldı ve tek tamamlanmış bildirim oluştu. İlk koşuda testin süreç kimliği eşleşmedi, test düzeltildikten sonra 3/3 cihaz testi geçti. Birim testleri ve debug APK başarılı. WorkManager zamanlaması ve gerçek sistem bildirimi açık.

10 Kasım güzergâh bildirimi Android teslimatı: SM-T500 üzerinde izole güzergâh risk bildirimi Android'e gönderildi. Bildirim metni ve test Activity'sine ilk açılışta ve Activity açıkken iletilen bildirim kimlikleri doğrulandı. Test 1/1 geçti. WorkManager zamanlaması ve gerçek güzergâh ekranına yönlendirme açık.

10 Kasım güzergâh bildirimi yönlendirmesi: Yeni bildirimler ROUTE_WEATHER eylemi ve seyahat kimliğini taşıyor. Eski bağlantılar destekleniyor. Özel karakterli kimlik, yedek kimlik ve geçersiz hedef test edildi. Android birim testleri ve debug APK başarılı. Gerçek güzergâh ekranına cihaz yönlendirmesi ve WorkManager zamanlaması açık.

10 Kasım güzergâh bildirimi gezinme testi: SM-T500 üzerinde izole Android NavHost, ROUTE_WEATHER bildiriminden üretilen hedefi açtı ve özel karakterli seyahat kimliğini değiştirmeden aldı. Birim testleri, debug APK ve hedefli cihaz testi başarılı. Sistem bildiriminden üretim ekranına tek akışta geçiş ve WorkManager zamanlaması açık.

10 Kasım güzergâh bildirimi hesap ayrımı: Samsung tablette Android'in teslim ettiği Intent, üretim çözümleyicisi ve izole Room kaydıyla sınandı. Doğru hesapta güzergâh hedefi ve okundu durumu doğrulandı; farklı hesapta istek reddedildi. 1/1 cihaz testi geçti. Gerçek uygulama ekranı ve WorkManager zamanlaması açık.

10 Kasım seyahat bildirimi ilk zamanlama: Cihazın yerel 09.00 hedefi tek zaman örneğinden hesaplanıyor. Yaz saati değişen günlerde gecikme gerçek geçen süreye göre belirleniyor. İki yeni zamanlama testi dahil Android birim testleri ve debug APK başarılı. WorkManager'ın 24 saatlik tekrarının cihazda gözlemi açık.

11 Kasım seyahat rehberi içerik kapsamı: Kullanıcı hedefi Türkiye il ve ilçeleri. Görünen kartlar CityPersonalityProvider, analiz metni TravelAiHelper üzerinden ayrı içerik kullanıyordu. İki yol LocalTravelGuides kataloğunda birleştirildi. İlçe plan kaydından taşınıyor. İlk içerik geçişi 12 il ve Çeşme/Alaçatı/Urla/Ayvalık içindir. Eksik konumlar genel gezi/yemek metniyle doldurulmuyor. Tüm il ve ilçe kapsamı, güncel etkinlik/restoran entegrasyonu, kişisel tercihlere göre seçim ve görsel cihaz kontrolü açık. Kaynaklar ve kapsam docs/SEYAHAT_REHBERI_KAPSAMI.md içinde.
11 Kasım rehber doğrulaması: İlk derleme Windows çıktı klasörü kilidiyle durdu. Gradle süreçleri kapatılıp tek süreçte tekrar derlendi. Android birim testleri ve debug APK başarılı. İlçe ayrımı, Türkçe/ASCII ad eşleşmesi, kapsam dışı yerler ve görünen rehberin ortak katalog kullanımı test edildi.

11 Kasım deneyim rehberi: Mevcut 12 il ve 4 ilçe/yerleşim için 33 somut deneyim eklendi; sanat, fotoğraf, el sanatları, yerel üretim ve aileyle keşif dahil. Seyahat türüyle eşleşen en fazla iki kart seçiliyor; analiz metni aynı seçimi kullanıyor. Kaynak düğmeleri eklendi. 455 birim testi hatasız geçti. Tüm Türkiye kapsamı, profil ilgi alanlarıyla seçim ve canlı etkinlik uygunluğu açık. Büyük yazı/açık-koyu tema cihaz doğrulaması ayrıca yürütülüyor.
11 Kasım deneyim kartı cihaz doğrulaması: SM-T500 üzerinde ayrı com.havamania test kimliğiyle 2/2 test geçti. Açık/koyu temada %200 yazı boyutu, dar kartta kaydırma, kaynak düğmesine erişim ve doğru URL teslimi doğrulandı. Kaynak tarayıcısındaki sayfa içeriği ve tam seyahat ekranı görsel kontrolü bu testin kapsamında değildir. Play com.havamania.mobile kurulumu değiştirilmedi.

11 Kasım beşli kontrol: Şehirsiz hava ekranına gerçek konum izni akışı ve yaklaşık konum desteği eklendi. Yerel seyahat kaydı başarılı olunca rehber otomatik açılır ve başlangıca kaydırılır. Rehberde tüm alanın kapanma hedefi olması düzeltildi. Ortak normal/cam kartlarda iç içe zemin/çerçeveler kaldırıldı; hava ölçümleri sadeleştirildi ve büyük yazıya esnetildi. Sürümlü Firestore rehber yenileme ve güvenli yayın aracı eklendi. 457 birim, 14 cihaz ve 5 yerel Firebase güvenlik testi geçti. Gerçek tablette yaklaşık konumla şehir çözümü doğrulandı. Canlı asistan izin uç noktası kimliksiz isteğe 401 verdi; gerçek hesapla mutasyon yapılmadı. Kuralların/içeriğin canlı yayını, tam takvim kayıt-sonrası uçtan uca kabul ve tüm özel ekranların görsel kabulü açık. Ayrıntılar docs/11_KASIM_BES_KONTROL.md ve docs/REHBER_YAYINLAMA.md içinde.

11 Kasım B5-1 devamı: Eski bildirim odağının yeni kayıt tarihini geri alması, reddedilen Room yazısının başarı sayılması, telefon düzeninde rehberin görünmemesi, rehber metninin güzergâhı açması ve görünmeyen takvim hata bildirimi düzeltildi. Son tur 7/7 gerçek takvim cihaz testi ve 457 JVM testi başarılı. İlgili 5 Room regresyonu da geçti. Kullanıcı verisi ve Play kurulumu değişmedi; USB ekran ayarı önceki 0 değerine geri yüklendi. Geniş B5-1 fiziksel telefon/gerçek oturum/süreç koşulları nedeniyle açık; sıradaki bağımsız yerel iş B5-2. Ayrıntı: 11_KASIM_OTOMATIK_REHBER_TESTI.md.

11 Kasım B5-2 devamı: İzin reddi ve GPS ayarlarına güvenli yönlendirme, ayarlardan dönüş, çift arama önleme, ilerleme/failure metni, manuel seçim ve 24 saatlik hesaba bağlı son otomatik şehir kaydı eklendi. Manuel varsayılan ve Firebase kuyruğu değişmiyor. 466 JVM testi geçti. Son toplu cihaz turu 9/10; GPS yeniden açılışı sonrası tek şehir çözümü sonuç alamadı, ayrı tekrar 1/1 geçti. Bu bulgu kapatılmadı; geniş B5-2 açık. Rapor: 11_KASIM_KONUM_DAYANIKLILIK_TESTI.md.

11 Kasım B5-2 soğuk başlangıç devamı: GPS yeniden açılışında ilk sağlayıcının 99 ms içinde boş sonuç verdiği ayrıştırıldı. İzin/hizmet kontrolleri ve tek toplam süre sınırı içinde yalnız erken boş sonuca bir kurtarma denemesi eklendi. Gerçek HomeScreen çevrimdışı geri dönüşü, eski önbellek şehir/koordinat onarımı ve eksik nem/rüzgâr/UV gösterimi düzeltildi; rüzgâr soğutmanın hız yerine seçilmesi kaldırıldı. 477 JVM testi, 2/2 gerçek konum testi, 8/8 HomeScreen/önbellek regresyonu geçti; son ölçüm değişikliği ardından HomeScreen 1/1 tekrar geçti. Geniş B5-2 kabulü açık. B5-3 sırasına boş günlük tahmin, yer adı ekleri ve eksik veri eşleyici kontrolleri eklendi. Ayrıntı: 11_KASIM_KONUM_SOGUK_BASLANGIC_VE_OFFLINE.md.

12 Kasım yerel B5-3 devamı: Tablet kullanıcı yanında olmadığı için cihaz kabulü bekletiliyor. Eksik ayrıntı ölçümlerinin varsayılan gözlemlere dönüşmesi ve NaN hissedilen sıcaklığın yuvarlamada çökmesi düzeltildi; gerçek sıfırlar korunur. Boş günlük tahmine açıklama eklendi; şehir eki ve iki yazım hatası düzeltildi. 482 JVM testi ve debug derlemesi başarılı. Görsel kabul açık. Sıradaki yerel iş: eksik veride uygunluk/öneri yorumları, günlük-saatlik sayısal doğrulama, hava kodu ve yön tutarlılığı. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım yerel uygunluk devamı: Eksik ölçümlerin tam uygunluk/100 puan sayılması engellendi; bilinmeyen değerlendirme nötr kart ve veri eksik açıklamasıyla gösteriliyor, bilinen riskler korunuyor. Ana ekran önerileri eksik/eski veride 20 derece varsaymıyor; soğuktan taze kar sonucu çıkarmıyor. Altı yeni test dahil 488 JVM testi ve debug derlemesi başarılı. Cihaz kabulü açık. Sırada asistanın ayrı yanıt yollarındaki varsayılanlar, günlük/saatlik sayısal doğrulama, hava kodu/yön tutarlılığı ve eski skor önbelleği var. Ayrıntılar: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım yerel asistan devamı: Kıyafet/aktivite/yağış yanıtlarında eksik veri koruması, gerçek hissedilen sıcaklık ve anlık sıcaklık seçimi düzeltildi. Yanlış şehir/gelecek tarihe bugünkü ölçümler taşınmıyor. Yağış kesinlik ifadeleri kaldırıldı; yüksek UV/nem ideal aktivite sayılmıyor. Hafta sonu eksik/eski yağışta gün seçmiyor. Yedi yeni regresyon dahil 495 JVM testi ve debug derlemesi başarılı. Cihaz ve canlı asistan doğrulaması açık. Sırada seyahat yanıtı, hafta sonu tarih/gün seçimi, ölü genel yanıt yolu ve günlük/saatlik sayılar var. Ayrıntı: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım hafta sonu/seyahat devamı: Tarihle aynı hafta sonu eşleştirme, mükerrer kayıt reddi, pazar günü geçmiş cumartesiyi önermeme, iki riskli/eşit yağışlı günde kazanan dayatmama eklendi. Analizsiz seyahat hava uygun iddiası ve çağrılmayan eski genel yanıt kodu kaldırıldı. Altı yeni test dahil 501 JVM testi ve debug derlemesi başarılı. Sıradaki yerel iş günlük/saatlik sayısal doğrulama, eksik kod/yön, seyahat özet kartı varsayımları ve eski skor önbelleği. Tablet kontrolleri açık. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım günlük/saatlik doğrulama: Sonlu olmayan sıcaklıklar, ters günlük aralıklar ve bozuk tarih/saatler eleniyor; geçersiz yağış yüzdeleri bilinmiyor kalıyor. Eksik yönün kuzey sayılması ve sıcaklık yokken rüzgâr soğutma hesaplanması kaldırıldı. Seyahat kartında 20 derece yedeği kaldırıldı. Beş yeni test dahil 506 JVM testi ve debug derlemesi başarılı. Sırada eski skor önbelleği, ana kart günlük tarih eşleştirmesi, eksik kod, günlük UV ve mükerrer tahmin zamanı kontrolleri var. Tablet kabulü açık. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım tarih/önbellek devamı: Ana kart ve uygunluk hesabı şehrin yerel bugünün tek kaydını kullanıyor; eksik/mükerrer günde başka günün ölçümleri taşınmıyor. Günlük UV yedeği doğrulanıyor. Sürümsüz eski önbellek skoru ölçümler korunarak değerlendirme güncellenmeli durumuna alınıyor. Dört yeni test dahil temiz derlemede 510 JVM testi, 0 hata; debug APK başarılı. Sırada önbellekte gün değişimi/süre aşımı, eksik hava kodu ve yinelenen zamanlar var. Cihaz kabulü açık. Ayrıntı: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım gün devri/veri yaşı devamı: Önbellek yerel gün değişimini tazelik koşuluna kattı; önceki günün günlük ölçümleri yeni güne taşınmıyor, eski veri uygunluk skoru nötrleşiyor. Eksik/tanınmayan mevcut hava kodunun metni Veri yok oldu. Dört yeni test dahil 514 JVM testi ve debug derlemesi başarılı. Sırada açık ekranda gün devri, bilinmeyen kod simge/tema/uygunluk ve mükerrer tahmin zamanları var. Room/ekran ve tablet kabulü açık. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım görünür ekran devamı: STARTED sırasında 30 saniyelik veri yaşı/gün devri kontrolü ve yeni eskime geçişinde tek yenileme eklendi. Bilinmeyen kod uygunluk/günlük öneride eksik sayılır; ana kart nötr simge, sıfır bulut yoğunluğu ve atmosfer efektsiz görünüm kullanır. Üç yeni test dahil 517 JVM testi ve debug derlemesi başarılı. Yaşam döngüsü/ağ isteği ve görsel cihaz kabulü açık. Sırada çevrimiçi geri dönüş kurtarma, mükerrer tahmin zamanları ve geç risk/öneri sonuçları var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım bağlantı kurtarma devamı: Görünür ekranda çevrimiçi geçiş ve STARTED dönüşü eski veri/hata için kontrollü yenileme istiyor; aktif istek ve UID kontrolleri var. Geciken akıllı uyarıya seçim/veri/hesap kontrolü eklendi; şehir değişiminde önceki uyarılar temizleniyor. Yerel günlük öneri kuyruğu kaldırıldı. Üç yeni karar testi dahil 520 JVM testi ve debug derlemesi başarılı. Ağ/lifecycle/geç sonuç cihaz kabulü açık. Sırada mükerrer ve sırasız tahmin zamanları ile ek iptal testleri var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım tahmin sırası devamı: Yeni saatlik/günlük eşleme ve eski liste seçim yardımcıları kronolojik sıralıyor; aynı parse edilmiş zamanın tüm mükerrer adayları belirsiz kabul edilip eleniyor. Üç yeni regresyon dahil 523 JVM testi ve debug derlemesi başarılı. Sırada geç uyarı/öneri iptal testleri, ham önbellek tüketicileri ve mükerrer güneş saatleri var. Cihaz/görsel kabul açık. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım gecikmiş iş devamı: Uyarı ayar okumasına ortak geçerlilik/iptal koruması bağlandı; isteğe bağlı okuma hatası ana hava yüklemesine taşınmıyor. Beş kontrollü gecikme testi dahil 528 JVM testi ve debug derlemesi başarılı. ViewModel/Firebase/ekran cihaz kabulü açık. Sırada ham önbellek tüketicilerinin mükerrer zaman ve güneş saati eşleştirmesi var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım tüketici/güneş eşleştirme devamı: Eski Room JSON listeleri okunurken sıra/mükerrer zaman normalizasyonu uygulanıyor. Tarihli asistan ve seçili güneş kaydı tek eşleşme arıyor; saatlik gündüz/gece hesabı mükerrer veya ters güneş aralığı kullanmıyor. Üç yeni test dahil 531 JVM testi ve debug derlemesi başarılı. Sırada akıllı yağmur uyarısının gerçek gelecek iki saat hesabı ve günlük ters güneş saatleri var. Cihaz kabulü açık. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım iki saatlik yağış devamı: Akıllı uyarı gerçek Instant aralığı ve şehir saat dilimiyle saat dilimlerini seçiyor; eski/mükerrer/belirsiz saatler uyarı üretmiyor. Yerel gün tekrar anahtarı ve yağmur kapalı ayarı sınandı. Altı yeni test dahil 537 JVM testi ve debug derlemesi başarılı. Bildirim/cihaz kabulü açık. Sırada bekleyen uyarıların zamanla temizlenmesi, diğer türlerin veri yaşı ve ters güneş aralığı var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım uyarı ömrü devamı: Görünür ekran kontrolü aynı kullanıcı/veri için mevcut ayarlarla uyarıları yeniden hesaplıyor; eski veri ve geçmiş yağış dilimi uyarısı korunmuyor. Ondalıklı sıcaklığın rakamları birleşmiyor; geçersiz ölçümler uyarı üretmiyor. Dört yeni test dahil 541 JVM testi ve debug derlemesi başarılı. Motor doğrulandı; ViewModel/cihaz döngüsü açık. Sırada canlı uyarı tercihi değişikliği ve günlük ters güneş aralığı var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım canlı uyarı tercihi devamı: Hesaba bağlı ayar Flow gözlemcisi değişiklikleri aynı hava kaydına uyguluyor; hava yenilemesi beklenmiyor. Eşit değerler tekrarlanmıyor, eski hesap olayları reddediliyor; hata uyarıları temizliyor ve iptal korunuyor. Beş yeni test dahil 546 JVM testi ve debug derlemesi başarılı. Gerçek ayar ekranı/cihaz kabulü açık. Sırada günlük ters güneş aralığı ve geçici ayar okuma hatasından toparlanma var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım güneş/ayar kurtarma devamı: Ana/günlük/eski önbellek güneş alanlarında ters/eşit aralıklar temizleniyor; tek geçerli ölçüm korunuyor. Ayar okuması geçici IO hatasında 1/2 saniyeyle en fazla iki ek kez deneniyor; iptal/UID kontrolü var ve aynı değer kurtarmada tekrar uygulanıyor. Beş yeni test dahil 551 JVM testi ve debug derlemesi başarılı. Cihaz/DataStore gerçek hata kabulü açık. Sırada tercih yazımının UID ayrımı, hata bildirimi ve kalıcılık incelemesi var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım tercih yazımı devamı: SmartAlertViewModel UID/nesil koruması, hesap değişiminde temizleme, kaydetme/yükleme durumu ve görünür hata eklendi. Düğmeler hazır değilken/yazma sürerken kapalı, değerler disk gözlemcisinden geliyor. Dört yeni test dahil 555 JVM testi ve debug derlemesi başarılı. DataStore yeniden açılış ve gerçek hesap/ekran kabulü açık. Sırada profil tercihleri ve hesap silme sırasında geç yazılar var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

12 Kasım silme/tercih devamı: Profil ve uyarı yazıları işlem içinde UID/silme/epoch kontrolü kullanıyor. Silme başlatma ve tamamlama onayı eski kuyruk tokenlarını geçersizleştiriyor. Uyarı kaydı reddedilirse hata döner. Dört yeni test dahil 559 JVM testi ve debug derlemesi başarılı. Gerçek DataStore/silme/Firebase kabulü açık. Sırada diğer doğrudan tercih yazıları ve sessiz profil ret bildirimi var. Rapor: 12_KASIM_YEREL_HAVA_VERI_VE_METIN.md.

13 Kasım kullanıcı isteği eklendi ve yerel/izole cihaz düzeltmesi yapıldı: Türkiye filtreli + dünya sorguları birleştirilir, TR önce, grup içinde yazılan ad öneki önce. Global kapsam korunur. 567 JVM testi, 2 arama UI ve 3 bekleyen izole DataStore cihaz testi geçti. Ana kart ters sıcaklık aralığı da düzeltildi. Gerçek oturumda arama, ülke satırları ve önceki ayar ekranı kabulü açık. Rapor: 13_KASIM_TURKIYE_ONCELIKLI_ARAMA.md.

## Devam — Ülke satırları ve kimliksiz konumlar

Hava aramasında il/ülke açıklaması görünür hale getirildi. Seyahat kalkış/varış arama bileşeni de aynı açıklamayı kullanır; eksik il adı boş virgül üretmez, aynı il adı tekrarlanmaz. Ülke adı yoksa ülke kodu; ikisi de yoksa açık bilinmiyor metni gösterilir.

Kimliği olmayan farklı konumlar yalnız id=0 nedeniyle tek satıra düşmez. Servis kimliği varsa o, yoksa ülke kodu/ad/koordinat birleşimi liste anahtarı olur. Ortak arama sonuç birleştirmesi de aynı anahtarı kullanır. Diğer ekranlardaki seçili/kayıtlı şehir karşılaştırmalarının yalnız id=0 ile çalışıp çalışmadığı ayrıca incelenecek.

Son tur: 571 JVM testi, 0 hata; SM-T500 üzerinde 4/4 cihaz testi. İkisi önceki Türkiye önceliği açık/koyu tema regresyonu, ikisi yeni aynı adlı Fransa/ABD konumlarının hava ve seyahat bileşeninde ayrı görünmesi ve doğru kaydın seçilmesi. Bu testler kontrollü sonuçlarla gerçek Compose bileşenlerini kullanır; gerçek oturumda yazı yazarak ağdan sonuç getirme ve seyahat kaydetme kabulü yerine geçmez.

Gradle testDebugUnitTest ve connectedDebugAndroidTest başarılı. Play kurulumu, kullanıcı hesabı ve Firebase verileri değiştirilmedi. Kullanıcının gradle.properties değişikliği korundu; push yapılmadı. Sırada seçili/kayıtlı konum kimliği eşleştirmesi ve önceki profil/uyarı ayarı ekranı kabulü var.

## Devam — Seçili ve varsayılan konum eşleştirmeleri

Hava seçicisinin şehir/ilçe adına bakarak farklı ülkelerdeki aynı adlı konumları seçili işaretlemesi kaldırıldı. WeatherViewModel güncel UID'ye ait istenen konumun koordinatını ve şehir/ilçe bilgisini kullanır; API'nin tahmin ızgarası koordinatı veya yalnız görünen isim kullanılmaz. Geçersiz koordinat seçili sayılmaz.

Şehir yönetiminde öneri ve kayıtlı satırlar ortak kayıt anahtarını kullanır. id=0 olan farklı konumlar aynı LazyColumn anahtarına düşmez ve hepsi varsayılan sayılmaz. Öneriler tekilleştirildikten sonra ilk beş alınır. İl/ülke açıklaması bu ekranda da ortak biçime alındı.

Son tur: 575 JVM testi, 0 hata; SM-T500 üzerinde 6/6 cihaz testi. Dört önceki arama/ülke satırı regresyonu ve iki yeni şehir yönetimi testi geçti. Yeni testler id=0 aynı adlı önerilerin ayrı kalmasını, tek varsayılan işaretini ve doğru ülkeye ait geri çağrıyı doğrular. Ağ, gerçek kayıt işlemi ve kullanıcı oturumu yerine kontrollü Compose girdileri kullanıldı.

Bulut kayıt kimlikleri, silme ve senkronizasyon kuyruğunun biçimi değiştirilmedi. İd'siz eski kayıtların gerçekten saklanması/silinmesi ve sunucuyla senkronizasyonu ayrıca denetlenecek; UI eşleştirmesi bu kalıcılık kabulünü kapatmaz. Görünen liste tekilleştirilirken kullanılan şehir sayısının silme düğmesi kurallarıyla tutarlılığı da sırada.

Play kurulumu, Firebase hesabı ve mevcut gradle.properties değişikliği korundu. Yeni release veya push yapılmadı. Önceki ayar ekranı, gerçek oturum ve mağaza kabul maddeleri açık.

16 Kasım konum silme güvenliği: Ekran ve DataStore işlemi aynı benzersiz kayıt/default kuralını kullanıyor. Mükerrer satırlar son konum korumasını aşamıyor. Kuyruk kimliği çakışan eski listelerde ekleme/silme, birleştirmenin veri kaybettirmemesi için reddediliyor ve neden gösteriliyor. 579 JVM testi ve 7/7 izole tablet testi başarılı. Önce eksik KSP dosyası ve kilitli R.jar nedeniyle iki derleme başarısız oldu; Temp altında ayrı buildDirectory ile temiz derleme/test geçti. Kalıcı eski kimlik onarımı, diğer tercih yazıları ve gerçek hesap/bulut kabulü açık. Rapor: 16_KASIM_KONUM_SILME_GUVENLIGI.md.

## Devam — Güvenli eski kayıt onarımı

Şehir listesi gözlemi başlarken DataStore işlemi içinde yalnız bütün alanları aynı olan tekrarlar temizlenir. Sıra korunur; varsayılan konum, eşitleme kuyruğu ve başka UID'nin verileri değiştirilmez. İkinci onarım yeni değişiklik üretmez. İsteğe bağlı bakım yazısı başarısızsa okunabilir kayıtların gözlemi devam eder; iptal yutulmaz.

Pozitif servis kimliklerinde de ad/ülke/koordinatı farklı kayıtlar aynı kimliği taşıyorsa çakışma tespit edilir. Bu durumda kayıtlar otomatik seçilip atılmaz. Ekran ham listeyi bu açıdan kontrol eder; tekilleştirme çakışmayı gizleyip silmeyi etkinleştirmez. Yazı engeli veya bozuk JSON varsa onarım veriyi değiştirmez.

Sonuç: 583 JVM testi, 0 hata; SM-T500 üzerinde 9/9 cihaz testi. Dört yeni onarım birim testi ve iki yeni DataStore testi eklendi. Mevcut silme, atomik işlem ve şehir yönetimi testleri de geçti. Yeni cihaz testinde onarım sonrası aynı dosya kapatılıp yeniden açıldı; temizlenmiş liste kalıcıydı. Varsayılan, kuyruk ve diğer UID anahtarları korundu. Gerçek hesap/Firebase yerine ayrı test dosyaları kullanıldı.

Yalıtılmış geçici buildDirectory ile testDebugUnitTest ve connectedDebugAndroidTest başarılı. Kullanıcının gradle.properties dosyası ve Play kurulumu korundu; yeni release/push yapılmadı.

Açık kalanlar: aynı kimlikli farklı konumların yetkili servis kayıtlarıyla doğrulanmış onarımı, uzak liste birleştirme ve varsayılan eşitleme yolları; bozuk kayıt için kullanıcıya özel kurtarma akışı; önceki gerçek oturum ve ayar ekranı kabulü. Bu tur otomatik kimlik yeniden ataması veya gerçek bulut verisi düzeltmesi yapılmadı.

## Devam — Uzak liste birleştirmesinde kimlik çakışması

mergeCityChanges artık aynı kimlikteki farklı sunucu kayıtlarını associateBy ile sessizce tek kayda indirmez. Yerel liste, gelen liste veya kuyruk kendi içinde çakışıyorsa DataStore birleştirmesi hata ile geri döner. Bekleyen işlem aynı kimlikli uzak kaydı hedeflediğinde koordinat/ülke kimliği de doğrulanır; pozitif kimlikte yalnız ad güncellemesi normal akışta korunur. Sıfır/negatif kimliklerde ortak kayıt eşleşmesi gerekir.

Kayıt ve kuyruk budama aynı edit işlemindedir; çakışmada ikisi de değiştirilmez. Gelen çelişkiyi otomatik onarmak veya eski yerel çelişkiyi yeni snapshot ile silmek yerine kayıtlar korunur. Var olan hata penceresi kimlik çakışması için özel açıklama kullanır.

Son tur: 587 JVM testi, 0 hata; SM-T500 üzerinde 7/7 izole cihaz testi. Dört yeni saf doğrulama testi ve iki yeni DataStore testi eklendi. Yeni cihaz testleri gelen/yerel çakışmada tüm preference haritasının korunduğunu, diğer UID'nin etkilenmediğini ve yanlış koordinata ait snapshot'ın bekleyen silmeyi doğrulayamadığını sınar. Önceki yeniden açılış, atomik işlem, onarım ve silme regresyonları da geçti. testDebugUnitTest ve connectedDebugAndroidTest başarılı.

Bu kontrol yerel snapshot birleştirmesini korur; uzak isteği gönderen dispatch/preflight yolunun kimlik doğrulaması ayrıca açıktır ve sıradaki önceliktir. Gerçek Firebase/backend mutasyonu yapılmadı; canlı silme güvenliği tamamlandı sayılmaz. Varsayılan konumun yalnız isimle eşleştirilmesi de sonraki incelemeye dahildir. Kullanıcı gradle.properties değişikliği korundu; release/push yapılmadı.

## Devam — Uzak konum gönderiminde transaction kontrolü

ThemeViewModel şehir dokümanına doğrudan set/delete göndermek yerine Firestore transaction içinde hedef belgeyi okur. Aynı şehir kimliği ve koordinat/ülke kontrolü yazı/silme hazırlanırken uygulanır. Hedef yoksa ekleme oluşturulabilir; zaten silinmiş belgeyi yeniden silmek gerekmez. Birden fazla kuyruk revizyonu aynı şehir kimliğini taşıyorsa ilkini seçerek gönderme yapılmaz.

Transaction callback'i her denemede okur ve captured coroutine Job, UID ve hesap silme engelini tekrar kontrol eder. Firestore transaction'larının eşzamanlı değişimde yeniden çalışabilmesi [resmî Firebase belgesinde](https://firebase.google.com/docs/firestore/manage-data/transactions) açıklanır. Okuma ve yazı aynı transaction'dadır; callback UI durumunu değiştirmez.

SDK tarafından sarılan kimlik hatasının cause zinciri korunuyorsa özel açıklama ve UNKNOWN gönderim engeli kullanılır. Dispatcher bu hatada işlemi onaylamaz. Zaman aşımı belirsizliğindeki mevcut kalıcı rezervasyon koruması sürer. İptalden önce commit aşamasına girmiş bir uzak işlemin geri alındığı iddia edilmez.

Sonuç: 594 JVM testi, 0 hata; SM-T500 üzerinde 14/14 cihaz testi. Yedi yeni yerel test; yanlış hedef, geçerli yazı/eksik silme, okuma sırasında oturum kapısı değişimi, SDK retry simülasyonu, mükerrer kuyruk, sarılmış hata ve dispatcher onayı kontrollerini kapsar. Bir yeni hata açıklaması büyük yazı cihaz testi eklendi; önceki 13 regresyonla koştu. testDebugUnitTest ve connectedDebugAndroidTest başarılı.

Bu tur Firestore transaction adaptörü derlendi, ancak gerçek Firestore veya emülatör transaction çalıştırılmadı. Retry/kimlik aşamaları üretim yardımcılarıyla kontrollü JVM senaryolarıdır. Gerçek SDK hata sarmalama, güvenlik kuralları, ağ kesintisi ve transaction commit davranışı ayrı kabul gerektirir. Canlı hesap/Firebase verisi değiştirilmedi; release/push yapılmadı.

Sırada varsayılan şehrin yalnız ada göre eşleştirilmesi ve ilgili kuyruğun doğrulanması var. Gerçek transaction/emülatör ve önceki mağaza/üretim kabul maddeleri açık.

## Devam — Varsayılan şehirde ad belirsizliği

ThemeViewModel'in profil gözlemcisi ve gönderim sonrası onay yolu artık ilk ad eşleşmesini seçmez. İsim normalize edilerek tek kayıt aranır; tamamen aynı tekrarlar sayılmaz. Aynı adlı farklı kayıtlar varsa yerel tercih korunur ve özel belirsizlik açıklaması gösterilir. Çözümlenen kayıt ile sunucudan gelen adın uyuşması DataStore işleminde de denetlenir.

Onaylanmış varsayılan tercih koruması, yalnız adı aynı diye kaldırılmaz; yerel listeden tekil çözümlenen kaydın kimliği/koordinatı bekleyen tercih ile de eşleşmelidir. Eski revizyon onayı yeni tercihi değiştirmez. Kimliği çözülemeyen, kayıtlı şehirler dışında seçilmiş bir konumun acknowledged koruması tutulabilir; bu yeni gönderim döngüsü oluşturmaz, dispatcher zaten acknowledged işlemi atlar.

Sonuç: 598 JVM testi, 0 hata; SM-T500 üzerinde 13/13 cihaz testi. Dört yeni birim testi, iki yeni izole DataStore testi ve bir büyük yazı açıklama testi eklendi. Aynı adla farklı konum, yanlış onay, eski revizyon, diğer UID'nin korunması ve uyuşmayan çözümde disk haritasının değişmemesi doğrulandı. Önceki varsayılan yeniden açılış ve geç sonuç regresyonları da geçti. testDebugUnitTest ve connectedDebugAndroidTest başarılı.

Önemli sınır: serverDefaultCity şu anda yalnız uid/name taşır. Yerel listeden kimlik çözülmesi, sunucunun o kimliği gerçekten taşıdığı anlamına gelmez. Platformlar arasında aynı adlı fakat listede bulunmayan yerleri kesin ayırmak için varsayılan şehir kimliği/konumu içeren uyumlu bir senkronizasyon sözleşmesi gerekir. Bu tur Firestore şeması, kurallar veya canlı profil verisi değiştirilmedi. Belirsiz onayların korunması ve yeniden deneme/yönlendirme deneyimi bu sözleşmeyle ayrıca ele alınacak.

Sıradaki öncelik: varsayılan konum için isim dışındaki kimlik bilgisinin geriye uyumlu taşınmasını hazırlamak ve yerel/emülatör doğrulamasını planlamak. Önceki gerçek Firestore transaction ve üretim/mağaza kabul maddeleri açık.


## Devam — Varsayılan konum kimliği sözleşmesi

Mevcut defaultCity adı korunurken aynı profil yazısında defaultCityLocation haritası da gönderiliyor. Harita version=1, id (Firestore Long), name, latitude, longitude, country, country_code, admin1/admin2/admin3 alanlarını taşır. country_code ve yönetim alanları null olabilir. Koordinatlar sonlu ve enlem -90..90, boylam -180..180 olmalıdır. İsim boş olamaz. Profil merge yazısı diğer alanları korumayı amaçlar; gerçek SDK/emülatör kabulü henüz yapılmadı.

UserProfileRepository yalnız sunucudan onaylanmış görüntüde bu haritayı yayınlar. Yeni harita varsa isimden ilk kayıt seçilmez; haritanın adı, sürümü, koordinatları ve kayıtlı listede aynı kimliğe sahip konumlarla tutarlılığı doğrulanır. Geçersiz harita ad eşleşmesine düşmez; işlem korunarak hata verilir. Kayıtlı listede bulunmayan manuel konum da haritayla çözümlenebilir. Harita yoksa önceki belirsizlik kontrollü ad çözümü kullanılır.

Doğrulama: testDebugUnitTest + assembleDebug başarılı. 604 JVM testi, 0 hata/atlama; altı yeni sözleşme testi. SM-T500 Android 12 üzerinde DefaultCityIdentityDeviceTest ve DefaultCitySyncStoreDeviceTest toplam 4/4 geçti. Yeni izole DataStore testi manuel konumun kimlikli onayını, bekleyen işaretin kalkmasını ve B hesabının değişmemesini doğruladı. Kullanıcının canlı Firebase verisine dokunulmadı; release/push yapılmadı.

Açık sınırlar: Firestore kuralları dosyasında aktif sahibin profil alanlarını yazmasına izin var; kurallar bu yeni alanın biçimini ayrıca doğrulamıyor. Emülatör denemesi firebase CLI/dependency kurulumu olmadığı için başlamadı; geçmedi sayılmalı. Gerçek SDK serileştirme, profil merge, A–B izolasyonu ve account_deletions işareti altında yeni alanın reddi ayrıca emülatörde doğrulanacak. Yeni alanın cihazda kodlanıp çözülmesi canlı sunucu kanıtı değildir.

Eski istemci yalnız defaultCity yazarsa önceki companion haritası kalabilir. İsim değişmişse yeni okuyucu çelişkiyi reddeder. Aynı adlı farklı bir yere eski istemciden geçilmesi yalnız adla tespit edilemez; eski istemciler için aynı adlı geçişte tam garanti yok. Legacy adı tek başına çözen geriye uyumlu yol da sunucunun kimlik kanıtı sayılmaz. Tüm yazarların kimlikli sözleşmeye geçmesi veya sunucuda uyumluluk/temizleme politikası gereklidir. Otomatik tahminle harita silinmez.

Sırada: yerel Firebase test bağımlılıklarını hazırlayıp yeni alanın emülatör kabul testlerini çalıştırmak; ardından eski istemci uyumluluğunu ve hata ekranındaki yeniden deneme/yönlendirme davranışını tamamlamak. Önceki canlı senkronizasyon, gerçek transaction ve mağaza kabul kapıları açık.


## Devam — Firebase emülatör kabulü

Yerel test bağımlılıkları package-lock üzerinden npm ci ile kuruldu; kilit dosyası ve üretim bağımlılıkları değiştirilmedi. Firebase CLI ile yalnız demo-havamania-audit projesinin localhost Firestore (8086) / Storage (9196) emülatörleri çalıştırıldı. Test koruması bu iki adres dışında çalışmayı reddeder. Canlı Firebase'e bağlanılmadı; kurallar dağıtılmadı.

npm test: 9/9 geçti, 0 hata/atlama. Dört yeni test yeni varsayılan konum haritasının JS Firestore SDK ile yazılıp okunmasını, merge ile displayName/interests alanlarının korunmasını, A–B/misafir erişiminin reddini, silme işaretiyle mevcut profilde yazının ve olmayan profilin yeniden oluşturulmasının reddini kapsıyor. Önceki rehber, profil/altkoleksiyon ve Storage testleri de geçti. PERMISSION_DENIED günlükleri beklenen negatif senaryolardır. Emülatörler başarı sonrası durdu.

Sonuç: önceki turdaki 'Firebase CLI eksik; emülatör başlamadı' engeli bu tur aşıldı. Bu kanıt JS SDK + yerel kurallar içindir; Android SDK üzerinden emülatöre bağlı uçtan uca senkronizasyon, Android transaction yarışları ve canlıya dağıtılmış kuralların kabulü yerine geçmez. Önceki 604 JVM / 4 cihaz sonucu bu tur yeniden çalıştırılmadı; Android kaynakları bu tur değiştirilmedi.

Yeni uyumluluk testi, eski istemcinin yalnız defaultCity alanını merge etmesinin önceki defaultCityLocation haritasını koruduğunu gerçekten doğruladı. Bu test sorunun giderildiği anlamına gelmez. Farklı ad çelişkisini Android reddediyor; aynı adlı farklı konum geçişi eski istemciden kimlik olmadan ayırt edilemez. Tüm yazarların kimlikli sözleşmeye geçmesi veya sunucu tarafında uyumluluk politikası açık. Kurallar yeni haritanın şeklini henüz ayrıca doğrulamıyor.

Sıradaki öncelikler: eski istemci/kimlik uyumluluğu ve varsayılan konum hata ekranında doğru kurtarma yönlendirmesi; sonra Android SDK ile gerçek emülatör senkronizasyon/transaction testleri. Test araçlarının npm engine/deprecation uyarıları ayrı araç bakımı maddesi olarak izlenecek; bu tur sürüm yükseltilmedi. Canlı servisler, gerçek cihaz uçtan uca kabulü ve Play yayın kapıları açık. Push/release yapılmadı.


## Devam — Konum eşitleme hatasında güvenli kurtarma

Hava ve Şehirleri Yönet ekranları artık üretimde aynı yeniden deneme politikasını kullanıyor. Kimlik çakışması, varsayılan ad belirsizliği, bekleme penceresi, oturum/sunucu reddi veya tanınmayan hata için kör yeniden gönderim düğmesi gösterilmiyor. Geçici bağlantı/zaman aşımı hatalarında düğme korunuyor. ViewModel eylemi de politika kapısıyla korunuyor; yalnız arayüzde gizlemekle yetinilmiyor. Belirsiz varsayılan ad açıklaması yerel tercihin korunduğunu ve doğru konumun yeniden varsayılan seçilmesi gerektiğini söylüyor; otomatik navigasyon eklenmedi.

Ek düzeltme: transport yeniden denemesi önceden tüm blockedReason değerlerini serbest bırakabiliyordu. Artık manuel bağlantı denemesi ilgisiz kimlik/ret bloklarını açmıyor. Yeniden giriş yolu yalnız AUTHENTICATION bloklarını açabiliyor. Hata kapanırken ve hesap değişirken yeniden deneme izni temizleniyor. Kimlik sorunu seçimle düzelmiyorsa destek/doğrulama gerekli; uygulama otomatik kayıt silmiyor veya kimlik tahmin etmiyor.

Doğrulama: son kaynakla testDebugUnitTest, assembleDebug ve assembleDebugAndroidTest başarılı; 608 JVM testi, 0 hata. Dört yeni politika testi geçici hata, sarılmış kimlik/ad hatası, bekleme/korumalı hata ve kullanıcı açıklamasını kapsıyor. İlk cihaz koşusunda tablet kilitliydi: 10 UI testi arayüze erişemedi, 3 izole veri testi geçti. Kullanıcı kilidi açtıktan sonra son APK ile aynı 13 test tekrar çalıştı ve 13/13 geçti. Bunlar CityMutationErrorUiTest (10 açık/koyu, 200% yazı ve eylem testi) ve DefaultCityIdentityDeviceTest (3 izole DataStore testi). İki yeni UI testi üretim politika yardımcısını kullanarak yanlış retry eyleminin pencere açıkken bulunmadığını kontrol ediyor. Gerçek Firebase başarısız isteği veya tam Activity/ViewModel ağ akışı bu fixture testlerinde çalıştırılmadı.

Sırada: Android SDK ile yerel Firebase emülatör senkronizasyon/transaction kabulü; eski istemcinin yalnız adı değiştirip eski kimlik haritasını bırakması için uyumluluk politikası; yeni harita biçiminin sunucu kurallarında doğrulanması. Önceki 9 Firebase emülatör testi bu tur tekrar koşulmadı, kurallar değişmedi. Canlı servis/mağaza kapıları açık; push/release yapılmadı.


## 17 Kasım — Firebase konum şeması doğrulaması

Yeni/değişen defaultCityLocation için biçim doğrulaması eklendi. Alt koleksiyon wildcard kuralının ana profil doğrulamasını geçersiz bırakması engellendi. Eski profil düzenlemeleri korunuyor. Yerel Firestore/Storage emülatöründe 24/24 test geçti (15 yeni). Rapor: docs/17_KASIM_FIREBASE_KONUM_KURALLARI.md. Canlı kurallar dağıtılmadı; Android SDK/emülatör senkronizasyonu ve eski istemcinin yalnız ad yazıp eski haritayı bırakması için uyumluluk politikası açık. Önceki mağaza/üretim kabul maddeleri korunuyor.


## 17 Kasım — Android SDK Firebase emülatör kabulü

Ayrı demo FirebaseApp ile Auth/Firestore bağlantısı ve test koşucusu eklendi. Debug loopback HTTP izni düzeltildi; release ağı değişmedi. Son koşu SM-T500 üzerinde 3/3 geçti: profil kimliği gerçek SDK serileştirme/okuma, hesap izolasyonu, üretim yardımcısıyla gerçek transaction kimlik koruması/silme/yazma. Rapor: docs/17_KASIM_ANDROID_FIREBASE_EMULATOR.md. Tam ViewModel/ekran uçtan uca kabulü, zorlanmış transaction retry, offline/hesap değişimi yarışı ve legacy ad-only uyumluluğu açık. Canlı dağıtım/push/release yapılmadı.


## 18 Kasım — Android bekleyen yazı ve hesap değişimi kabulü

Yerel Firebase Android SDK testleri 3 yeni senaryoyla 6/6 geçti: pending profil yazısı/sunucu onayı, rezervasyon sonrası A–B değişiminde gönderimin engellenmesi, uzak commit sonrası hesap değişiminde yerel onayın bastırılması ve A hesabında idempotent yeniden deneme. Rapor: docs/18_KASIM_FIREBASE_AG_VE_HESAP_GECISI.md. İlk ağ testi disableNetwork ile transaction başarısızlığı bekliyordu; SDK/emülatörde tamamlanınca fiziksel kesintiyle eşdeğer olmadığı kaydedilip cache/pending yazı kapsamına düzeltildi. Gerçek taşıma kesintisi, süreç ölümü + kalıcı kuyruk, zorlanmış transaction retry/silme yarışı ve legacy uyumluluk açık. Üretim Kotlin/kurallar değişmedi; canlı dağıtım/push/release yapılmadı.


## 18 Kasım — DataStore diski + SDK kuyruk kabulü

7/7 Android emülatör testi geçti. Yeni test gerçek DataStore dosyasını kapatıp iki kez açarak tamamlanmış uzak silmenin onaysız kalması, reservation bekleme sınırının/revision değerinin korunması, B hesabında A kuyruğunun gönderilmemesi ve A hesabında süre dolunca idempotent onay/temizliği doğruladı. Rapor: docs/18_KASIM_FIREBASE_AG_VE_HESAP_GECISI.md son bölüm. DataStore yeniden açılışı tamamlandı; gerçek OS süreç ölümü/reboot ve tam Activity/ViewModel yeniden açılışı açık. Üretim Kotlin değişmedi. Taşıma kesintisi/geç commit, zorlanmış retry/silme yarışı, eski istemci uyumluluğu ve önceki yayın kapıları açık. Push/release yapılmadı.


## 18 Kasım — Yeni Android sürecinde kuyruk kurtarma

İki aşamalı npm run test:android:restart başarılı: prepare 1/1 ve QA force-stop sonrası farklı PID ile resume 1/1. Aynı emülatör UID, kalıcı revision/bekleme kaydı ve idempotent silme onayı doğrulandı. Normal SDK regresyonu XML: 8 test, 0 hata, 1 planlı atlama (önceki 7 senaryo geçti; özel süreç yöntemi ayrı koşuldu). Rapor: docs/18_KASIM_FIREBASE_SUREC_YENIDEN_BASLATMA.md. Gerçek süreç yeniden yaratılması fixture düzeyinde tamamlandı; tam Activity/ViewModel otomatik açılışı, reboot/saat değişimi, yazı ortasında öldürme, taşıma kesintisi ve transaction çatışma/hesap silme yarışı açık. Üretim kodu/kurallar değişmedi; eski istemci uyumluluğu ve mağaza kapıları korunuyor. Push/release yapılmadı.


## 18 Kasım — Gerçek transaction retry kimlik kontrolü

SDK ilk şehir okumasından sonra başka yazıyla kimlik değiştirilip transaction yeniden denemeye zorlandı. En az iki callback denemesi, yalnız ilk eski görüntüde silme aşamalanması ve yeni kimlikte silmenin reddi/sunucu kaydının korunması doğrulandı. Normal Android emülatör koşusu XML: 9 test, 0 hata, 1 planlı süreç testi atlaması; 8 SDK senaryosu geçti. Rapor: docs/18_KASIM_FIREBASE_AG_VE_HESAP_GECISI.md son bölüm. Bu yarış kabulü tamamlandı; taşıma kesintisi/geç commit, silme işareti yarışı, tam açılış/reboot ve legacy uyumluluk açık. Üretim kodu/kurallar değişmedi; push/release/canlı dağıtım yapılmadı.


## 18 Kasım — Hesap silme işareti transaction yarışı

27/34 yerel Firestore/Storage kural testi geçti; üç yeni JS SDK yarışı ilk şehir okumasından sonra deletion marker oluştuğunda silme, oluşturma ve admin temizliğinden sonra yeniden oluşturmayı permission-denied ile engelledi. Rapor: docs/18_KASIM_HESAP_SILME_YARISI.md. Bu JS SDK/kural kabulüdür; tam Android AccountDeletionManager/backend/Auth/cihaz temizliği birlikte doğrulanmadı. Üretim kodu/kurallar değişmedi. Fiziksel taşıma/timeout/geç commit, tam Android silme/kurtarma, reboot ve legacy uyumluluk açık; canlı dağıtım/push/release yapılmadı.

## 18 Kasım — Gerçek localhost TCP kesintisi

Özel npm run test:android:transport 1/1 geçti. Canlı socket'ler kapatılıp SDK okuması altında gerçek dispatcher timeout'u, kalıcı reservation/onaysız kuyruk, geri bağlantıda eski görevden sıfır delete ve süre sonrası yeni istekle güvenli silme/onay doğrulandı. Üretim timeout değişmedi; test 250 ms kullanır. Normal SDK regresyonu XML: 10 test, 0 hata, 2 planlı özel mod atlaması; sekiz normal senaryo geçti. Rapor: docs/18_KASIM_FIREBASE_TCP_KESINTISI.md. Kesinti okumadan önceydi; commit sonrası yalnız yanıt kaybı ve commit ortası kesinti hâlâ açık. Üretim TLS/modem/Doze, tam açılış, Android silme/reboot ve legacy uyumluluk da açık. Üretim kodu/kurallar değişmedi; canlı dağıtım/push/release yapılmadı.
## 18 Kasım — Commit sonrası kaybolan yanıt kabulü

Yanıt kaybı özel testi 1/1 geçti: bağımsız aynı-hesap SDK gözlemcisi uzak silmenin tamamlandığını, asıl Task'in onay almadığını doğruladı; dönüş byte'ları düşürüldü. Timeout sonrası kalıcı kuyruk/reservation korundu; geri bağlantı sonrası erken retry engellendi ve süre sonrası ikinci delete aşamalanmadan idempotent onay/temizlik tamamlandı. Önceki TCP özel testi de 1/1 yeniden geçti. Normal SDK XML: 11 test, 0 hata, 3 planlı özel mod atlaması; sekiz normal senaryo geçti. Rapor: docs/18_KASIM_FIREBASE_YANIT_KAYBI.md. Üretim kodu/kurallar değişmedi. Fixture düzeyinde commit sonrası yanıt kaybı tamamlandı; tam Activity/ViewModel kurtarma, Android silme birleşimi, restart/ağ kaybı birleşimi, üretim TLS/modem/Doze, reboot ve legacy uyumluluk açık. Canlı dağıtım/push/release yapılmadı.
## 18 Kasım — Süre dolunca otomatik kurtarma eksikliği düzeltildi

Üretimde giriş/açılış denemesi tek seferdi; bekleme süresi dolunca yeni gönderimi başlatan yol yoktu. ThemeViewModel'e hesap scope'una bağlı, IO üzerinde ve mevcut saat/reservation/kimlik kapılarını kullanan tek sıralı kurtarma döngüsü eklendi. Bloke/onaylı kayıtlar gönderilmez; silme kapısı ve hesap değişimi korunur. 615 JVM testi geçti. Gerçek diskteki reservation ile üretim döngüsünün süre dolunca tek SDK gönderimi yapması doğrulandı; normal SDK XML 12 test/0 hata/3 planlı özel mod atlaması, dokuz senaryo başarılı. Rapor: docs/18_KASIM_KONUM_OTOMATIK_KURTARMA.md. Tam Activity açılışı, yeni döngünün özel süreç/ağ kaybıyla birleşimi, gerçek Doze/reboot, Android silme birleşimi ve legacy uyumluluğu açık. Canlı dağıtım/push/release yapılmadı.
## 18 Kasım — Otomatik döngü + iki ağ kaybı modu

Yeni otomatik kurtarma TCP kesintisi ve commit sonrası yanıt kaybı özel testlerine bağlandı. Son retry artık testten elle çağrılmıyor; üretim döngüsü sanal elapsed süreyi bekleyip kendisi gönderiyor. Süre öncesi sıfır gönderim, sonrasında tek send ve kayıp yanıtta ikinci delete olmadan onay/kalıcı kuyruk temizliği doğrulandı. İki özel koşu ayrı ayrı 1/1 geçti. Rapor: docs/18_KASIM_KONUM_OTOMATIK_KURTARMA.md son bölüm. Üretim kodu değişmedi; 615 JVM/dokuz normal SDK bu tur tekrar koşulmadı. Tam Activity açılışı, otomatik döngünün gerçek süreç yeniden başlatmasıyla birleşimi, Android silme/reboot/Doze ve legacy uyumluluk açık. Canlı dağıtım/push/release yapılmadı.
## 18 Kasım — Otomatik kurtarma + yeni süreç kabulü

İki aşamalı QA force-stop testi üretim kurtarma döngüsüyle yeniden geçti: prepare 1/1, farklı PID ile resume 1/1. Cihazdan alınan saat/boot durumu ile kalıcı reservation ve aynı emülatör UID geri geldi; erken send engellendi, kalan süre sanal ilerletilince döngü son gönderimi kendisi yaptı ve kuyruk temizlendi. Rapor: docs/18_KASIM_FIREBASE_SUREC_YENIDEN_BASLATMA.md son bölüm. Üretim kodu değişmedi; tam Activity açılışı, gerçek reboot/Doze, Android silme birleşimi, canlı servis/mağaza ve legacy uyumluluk açık. Yüzdeye dayanak olacak tam kapanış envanteri olmadığı rapor başında belirtildi. Canlı dağıtım/push/release yapılmadı.
## 18 Kasım — Bağımsız gönderim iptalinin worker'ı durdurması düzeltildi

Parent Job aktif/UID aynı olduğu halde tek send CancellationException'ının tüm kurtarma worker'ını bitirmesi önlendi; gerçek Job/oturum iptali korunur. Yeni testle 616 JVM geçti. Yeni gerçek SDK revizyon yarışı, eski batch görüntüsü dururken ikinci şehir güncellense de dispatcher'ın yalnız yeni revision/payload'ı gönderdiğini doğruladı. Normal SDK XML: 13 test, 0 hata, 3 planlı özel mod atlaması; on normal senaryo geçti. Rapor: docs/18_KASIM_KONUM_OTOMATIK_KURTARMA.md son bölüm. Tam Activity/silme/reboot/Doze ve canlı/mağaza/legacy kabulü açık; push/release/canlı dağıtım yapılmadı.
## 18 Kasım — Profil dönüşüm/kimlik hatası ve kapanmayan hata akışı

Firestore toObject exception'ı yakalandı; profil Loading/Missing/Failed/Ready olarak ayrıldı. Yanlış UID reddedilir, eksik UID yalnız path sahibiyle bellekte tamamlanır. Failed/Loading profil oluşturma yoluna gitmez; eski authoritative şehir ve profil temizlenir. Force refresh dinleyiciyi gerçekten yeniler. Hata penceresinde kapatma refresh çağırmaz; retry/vazgeç ayrıldı. 622 JVM, normal SDK XML 15 test/0 hata/3 planlı özel mod atlaması (12 başarılı), 3/3 izole UI testi geçti. İlk isPremium tür testi alan eşlemesi nedeniyle timeout oldu; name yanlış türüyle son koşu geçti. isPremium/premium eşleme ve istemci yazma yetkisi ayrı açık öncelik olarak kaydedildi; tahmini şema değişikliği yapılmadı. Rapor: docs/18_KASIM_PROFIL_OKUMA_DAYANIKLILIGI.md. Tam Activity/UID saved-state/offline ve Android silme/yayın kapıları açık; canlı dağıtım/push/release yapılmadı.
## 18 Kasım — Premium profil alanı koruması

Yerel kabul: 631 JVM, 34 Firestore/Storage kural testi ve 13 Android Firebase SDK senaryosu geçti. SDK XML toplamı 16; üç özel ağ/süreç modu bu normal koşuda bilerek atlandı. Profil DTO üyelik alanı yazmıyor; iki eski/yeni alan adı açıkça okunuyor; bekleyen yerel yazı üyelik onayı sayılmıyor. İstemcinin premium bayrağını değiştirmesi kurallarla engellendi. Canlı dağıtım yapılmadı. Tarihsel bayrakların yetkili abonelik kaynağıyla denetimi, eski sürüm yazım uyumluluğu, Admin true → Android dinleyici kabulü ve gerçek satın alma/abonelik ayna güncellemesi açık. Ayrıntı: 18_KASIM_PREMIUM_ALAN_GUVENLIGI.md. Sıradaki bu paketin yerel işi: yetkili emülatör fixture ile sunucu üyelik aynasının verilmesi/geri alınması ve profil dinleyicisine geçişi.
## 18 Kasım — Premium sunucu dinleyicisi kabulü

Yetkili yerel fixture → gerçek Android Firebase SDK → UserProfileRepository akışında üyelik verilmesi, eski premium alanına geçiş, normal profil düzenlemesinde aynanın korunması, istemci müdahalesinin reddi, sunucudan geri alma ve bozuk/çelişkili veriden toparlanma geçti (özel koşu 1/1, sıfır hata). Önceki bölümde açık kalan Admin true → Android dinleyici kabulü yerel demo ortamı için kapandı. Canlı bayrak denetimi/kuralların dağıtımı, eski sürüm uyumluluğu ve gerçek mağaza/SQL ödeme akışı açık kalır. Ücretli hesabın tam ayarlar ekranında görsel kabulü ayrıca açık. Ayrıntı: 18_KASIM_PREMIUM_SUNUCU_SENKRONIZASYONU.md. Sonraki bağımsız yerel iş: aynı profil dinleyicisinin A→B hesap değişiminde ve geciken eski hesap güncellemesinde üyelik/veri izolasyonu.
## 18 Kasım — Profil A–B izolasyonu yerel kabulü

Gerçek demo Auth ile A→B→A geçişi, SDK callback olayını kontrollü geciktirme, B seçildiği anda eski profil/şehir/üyeliğin temizlenmesi, geçiş boyunca yayımlanan tüm dolu profillerin yalnız B'ye ait olması, B'nin A profilini sunucudan okuyamaması ve bozuk A kaydının düzeltilince yeniden okunması doğrulandı. Önceki üyelik sunucu testiyle özel koşu 2/2 geçti; 631 JVM testi yeniden hatasız. Varsayılan callback yürütücüsü ana iş parçacığı olarak korundu; testte ayrı yürütücü verilebiliyor. Bu kabul repository + gerçek SDK katmanıdır, tam login/ayarlar/theme ekranı kabulü değildir. Ayrıntı: 18_KASIM_PROFIL_HESAP_IZOLASYONU.md. Sıradaki yerel iş: tam profil/ayarlar tüketicilerinin hesap değişimi ve Activity yeniden oluşturulmasında ad/şehir/üyelik tutarlılığı.
## 18 Kasım — Hesapla birlikte kapanan ekran pencereleri

Profil/ayarlar tüketicilerinin incelemesinde kullanıcıya bağlı olmayan geçici pencereler bulundu ve düzeltildi. Ayarların silme/çıkış/tema/dil/üslup/bilgi durumları etkin UID ile sıfırlanıyor; profil bilgi/istatistik pencereleri de aynı hesap kapsamına bağlandı. Silme/çıkış onayı pencere hesabı hâlâ etkinse çalışıyor. Gerçek silme composable'ı ile A→B, çıkış ve Compose save/restore sonrası parolanın/onayın temizlenmesi doğrulandı. Son kaynaklarla 631 JVM ve 8 UI testi sıfır hatayla geçti. Bu yalnız bileşen ve Compose durum yenileme kabulüdür; tam gerçek Auth–ThemeViewModel–ProfileScreen/SettingsScreen Activity.recreate, ad/şehir/premium ve süreç ölümü kabulü açık kalır. Sıradaki yerel iş bu tam tüketici/Activity testidir. Ayrıntı: 18_KASIM_HESABA_BAGLI_EKRAN_PENCERELERI.md.
## 19 Kasım — Gerçek Activity bileşen kabulü

Ayrı debug fixture Activity içinde gerçek profil başlığı, premium ayarlar kartı ve silme penceresiyle iki ActivityScenario.recreate testi geçti. Ad/şehir/üyelik fixture ViewModel üzerinden korunuyor; silme penceresi ve parola geri yüklenmiyor. A→B sonrası yeniden oluşturma A'nın adını/şehrini/premium kartını geri getirmiyor. 631 JVM + 2 cihaz testi sıfır hatayla geçti. Bu, yalnız Compose yeniden kurma değil gerçek Android Activity yeniden oluşturmadır; üretim ViewModel/servislerle tam SettingsScreen/ProfileScreen kabulü henüz değildir. Yeni ürün hatası bulunmadı. Sıradaki yerel iş: tam tüketici testi için Auth/repository/yerel tercihlerde güvenli test enjeksiyon sınırını hazırlamak. Canlı/süreç ölümü/tam navigasyon kabulü açık. Ayrıntı: 19_KASIM_PROFIL_AYARLAR_ACTIVITY_TESTI.md.
## 19 Kasım — Gerçek üretim ProfileViewModel kabulü

ProfileViewModel için mevcut public Application constructor korunarak internal test enjeksiyonu eklendi. Gerçek ViewModel ayrı demo Auth/Firestore/repository ile A→çıkış→B, bozuk B kaydı ve sunucudan düzeltme, ViewModelStore.clear sonrası güncellemenin durması senaryosunu geçti. Snapshot yazımı testte belleğe gözleniyor; canlı DataStore/Storage/hesap silme yok. Storage ilk avatar işlemine kadar oluşturulmuyor. 631 JVM ve 14 aktif Android SDK senaryosu geçti; XML 19 toplam / 5 özel mod atlandı / sıfır hata. Tam ProfileScreen/SettingsScreen Activity kabulü hâlâ açık: sıradaki ThemeViewModel ve yerel tercihlerin güvenli test bağlamına alınmasıdır. Ayrıntı: 19_KASIM_URETIM_PROFIL_VIEWMODEL_TESTI.md.
## 19 Kasım — Gerçek ThemeViewModel/DataStore kabulü

Üretim ThemeViewModel için dar internal enjeksiyon eklendi; public Android constructor korundu. Ayrı demo Auth/Firestore ile gerçek QA DataStore'da yalnız demo UID ad/şehir anahtarları hazırlandı; A→çıkış→B, eski A tercih değişikliğinin B son durumunu bozmaması, B sunucu üyelik verme/geri alma ve ViewModelStore.clear sonrası yerel güncellemenin durması geçti. Test UID anahtarları sonunda temizlendi. 631 JVM ve üç özel Firebase senaryosu sıfır hatayla geçti. Yeni üretim hatası bulunmadı. Snapshot kalıcılığı/default-city sunucu yazımı, senkronizasyon kapısı ve gerçek hava önbelleği bu koşunun kapsamı değildir; tam ekran Activity kabulü kapanmadı. Sıradaki: profil snapshot'ının demo oturumuyla güvenli kalıcılık testi, sonra üretim ViewModel'leriyle Activity fixture birleşimi. Ayrıntı: 19_KASIM_URETIM_THEME_VIEWMODEL_TESTI.md.
## 19 Kasım — Snapshot gerçek disk ve geciken yazı kabulü

Snapshot eşlemesi tek üretim yolunda tutularak açık DataStore/oturum/engel/yazı nesli alan internal sınır eklendi; public varsayılan Firebase ve hesap silme koruması korundu. Ayrı test dosyasında gerçek demo Auth A→B değişimi sırasında kuyruktaki A snapshot'ı ve geçersiz yazı neslinin kaydı engellendi. Engel açık yazı reddedildi. DataStore tamamen kapatılıp aynı disk dosyası yeni örnekle açıldı; A/B alanları doğru ve ayrı okundu, fotoğraf null temizliği geçti. 631 JVM + 15 aktif SDK senaryosu hatasız; XML 21 toplam / 6 özel mod atlandı. Bu süreç ölümü veya tam ekran kabulü değildir. Sıradaki: gerçek ProfileViewModel snapshotWriter'ını bu korumalı kalıcılığa bağlayıp Activity/Theme tüketicileriyle birleştirmek. Ayrıntı: 19_KASIM_PROFIL_SNAPSHOT_DISK_TESTI.md.
## 19 Kasım — Üretim ViewModel/snapshot/Activity birleşimi geçti

Demo Firestore → gerçek UserProfileRepository/ProfileViewModel → korumalı snapshot/gerçek DataStore → gerçek ThemeViewModel → profil başlığı/premium kartı zinciri debug Activity'de birleştirildi. Gerçek Activity.recreate sırasında ViewModel'lerin korunması, parola/onayın kapanması, uzaktaki ad değişikliğinin diske ve ekrana yansıması, A→B sonrası ikinci recreate'de eski ad/premiumun dönmemesi geçti. Son özel koşu 4/4, sıfır hata. İlk kilitli cihaz ve Compose saatini ilerletmeyen bekleme hataları test altyapısında giderildi. Bu tam ProfileScreen/SettingsScreen navigasyonu veya süreç ölümü kabulü değildir; şehirler yerelden hazırlanır, canlı varsayılan Auth ve hesap silme/hava servisleri bu testte kullanılmaz. Sıradaki: birleşik akışın çevrimdışı yeniden açılışı ve bozuk veri/hata sonrası toparlanması. Ayrıntı: 19_KASIM_BIRLESIK_PROFIL_ACTIVITY_TESTI.md.
## 20 Kasım — Çevrimdışı profil ve bozuk kayıttan toparlanma

Beş özel senaryo hatasız geçti. Kalıcı named demo Firestore istemcisi disk önbelleğiyle yeniden açıldı; çevrimdışı A profili okundu ama cache premium alanı yeni sunucu onayı sayılmadı. Çevrimdışı B hesabında A verisi görünmedi; önbelleksiz durum sunucu Missing sayılmadı. Ağ açılınca yanlış tür güvenli hataya dönüştü ve düzeltmeyle toparlandı. Birleşik üretim ViewModel/DataStore/Activity testi çevrimdışı recreate ve bozuk ad → Error/premium temizliği → düzeltme ile genişletildi, geçti. Üretim kaynaklarında yeni değişiklik veya bu kapsamda yeni hata yok. Tam soğuk açılış/uçak modu/süreç ölümü/full navigasyon açık. Sıradaki: önbelleksiz ilk çevrimdışı girişte Loading için görünür açıklama/yeniden deneme/geri dönüş kabulü. Ayrıntı: 20_KASIM_CEVRIMDISI_PROFIL_TOPARLANMA.md.
## 20 Kasım Profil yükleme ve hata arayüzü düzeltildi

Profil yokken tüm durumlarda yükleme gösterilmesi sorunu giderildi. Gerçek ProfileScreen ilk beklemede açıklama/geri dönüş, sekiz saniye sonunda gecikme açıklaması/yeniden deneme, gerçek hatada doğrudan hata metni/eylemler gösteriyor. Hata penceresi kapatılınca sonsuz gösterge kalmıyor. Yeniden deneme ViewModel.refresh ve yerel beklemeyi sıfırlar; hesap değişimi eski gecikmeyi taşımaz. 631 JVM + 6 UI testi sıfır hatayla geçti. Bu gerçek bileşenin izole UI kabulüdür; tam ürün navigasyonu kapanmadı. Sıradaki: yeni yükleme bileşenini üretim ViewModel/Activity fixture'ına bağlayıp önbelleksiz çevrimdışı → yeniden dene → ağ geri geldiğinde toparlanma akışını birleştirmek. Ayrıntı: 20_KASIM_PROFIL_YUKLEME_HATA_ARAYUZU.md.
## 20 Kasım Önbelleksiz profil arayüzü birleşik kabulü

Üretim ViewModel/debug Activity senaryosuna yeni yükleme bileşeni bağlandı. Firestore çevrimdışıyken önbelleksiz B hesabında yükleme → sekiz saniyede açıklama/yeniden dene → gerçek refresh → yüklemede Activity.recreate → geri callback → ağ açıldığında profil snapshot/diske/ekrana toparlanma geçti. Çevrimdışı bekleyen yazı olmadığı da doğrulandı. Son kaynakla genişletilmiş beş özel senaryo hatasız; bu yeni beş ayrı sorun çözüldü anlamına gelmez. Üretim değişikliği bu tur yok. Tam ürün navigasyonu, gerçek geri rota, süreç ölümü ve uçak modu açık. Sıradaki yerel kontrol: açık tema/dar telefon/büyük yazıda yeni profil durumlarının eylem erişilebilirliği. Ayrıntı: 20_KASIM_ONBELLEKSIZ_PROFIL_ACTIVITY.md.
## 20 Kasım Profil dar ekran ve erişilebilirlik kabulü

320×480 dp açık telefon ve 480×240 dp koyu kısa görünüm alanlarında yüzde 200 yazıyla profil durum bileşeni sınandı. Son kaynaklarla 631 JVM + 6 UI testi hatasız. Metin düzeni/kaydırma/eylem erişimi, 48 dp düğme yüksekliği ve bağımsız eylemler doğrulandı. Yükleme açıklaması ve başlık/live-region semantiği eklendi. Görsel kontrolde koyu tema düğmesindeki varsayılan mor metin sızıntısı bulundu; profil eylemleri açıkça uygulama tema renklerine bağlandı ve son görüntüden doğrulandı. Bu fiziksel telefon/TalkBack/tüm ekran kabulü değildir. Sıradaki: diğer ekranlarda düğme renkleri ve ortak tema token tutarlılığı incelemesi. Ayrıntı: 20_KASIM_PROFIL_DAR_EKRAN_ERISILEBILIRLIK.md.
## 20 Kasım Ortak Material tema kaynağı düzeltildi

Varsayılan mor onPrimary/tonal rolleri ve mevsimsel paletle farklı Material düğme renkleri ortak kaynakta düzeltildi. Renk şeması ThemeFactory paletinden üretiliyor; dolgu/yazı, container/yüzey, metin ve ters yüzey eylemleri merkezi okunurluk hedefine bağlandı. Profil bileşeninin yerel renk yaması kaldırıldı. Son kaynaklarla 635 JVM + 7 UI testi hatasız; altı sabit tema birim testinde, koyu/açık ve ilkbahar/sonbahar varsayılan düğmeler UI testinde doğrulandı. Profil/dil seçimi regresyonları ve iki sentetik görüntü de kontrol edildi. Tüm özel bileşenler veya tüm ekranlar kapanmadı. Sıradaki: özel gradyanlı primary/secondary düğmelerin yazı/dolgu, devre dışı ve büyük yazı/dar ekran kırpılma kabulü. Ayrıntı: 20_KASIM_ORTAK_MATERIAL_TEMA.md.
## 20 Kasım Özel gradyanlı düğmeler düzeltildi

İkincil düğmenin sabit yükseklik/tek satır kesmesi kaldırıldı; metne göre büyüyor ve en az 48 dp korunuyor. İki düğme fillMaxWidth=false değerini iç kutuda da uyguluyor. Birincil gradyan için tek okunabilir ön plan seçiliyor, gerekli kış paleti tonlanıyor; açık tema yükleme göstergesi textPrimary kullanıyor. İkincil yükleme semantiği eklendi. Son kaynakla 638 JVM + 9 UI testi sıfır hatayla geçti; altı tema gradyanı, büyük yazı/ikonlu uzun etiket, pasif/yükleme tıklama engeli ve seçili hesap/profil diyalogları doğrulandı. Tüm ekranlar veya TalkBack kapanmadı. Sıradaki: giriş/kayıt ekranlarının klavye, dar görünüm ve büyük yazı yerleşimi. Ayrıntı: 20_KASIM_OZEL_DUGME_GRADYAN_VE_YERLESIM.md.
## 20 Kasım Giriş ve kayıt klavye ve büyük yazı düzeltmeleri

Giriş/kayıt form içerikleri servis callback'lerinden ayrıldı. IME odak zinciri/gönderim koşulları, işlem sırasında alan kilidi, odak görünümü, E-posta etiketi ve Türkçe büyük harf dönüşümü düzeltildi. Karşılama kaydırması ve bağlantıların satıra yayılması eklendi; kayıt onayı tek checkbox semantiğinde. Son kaynaklarla tablette 7 UI testi hatasız; sistem klavyesi açılma/kapanma, yanlış şifre/onaysız kayıt engeli, yüzde 200 yazıda eylemlere kaydırarak erişim ve özel düğme regresyonları geçti. 638 başarılı JVM sonucu UP-TO-DATE olarak yeniden kullanıldı. Canlı Auth veya fiziksel telefon kabulü kapanmadı. Sıradaki: AuthViewModel yinelenen istek/coroutine iptali/kayıt profil hazırlığı; ardından form Activity yenileme ve parola sıfırlama akışı. Ayrıntı: 20_KASIM_GIRIS_KAYIT_KLAVYE_YERLESIM.md.
## 20 Kasım Giriş işlemlerinde çift gönderim ve iptal koruması

AuthViewModel giriş/kayıt/parola sıfırlamaya senkron rezervasyon alan ortak AuthOperationRunner bağlandı. İkinci servis çağrısı engelleniyor; coroutine iptali hata metnine çevrilmiyor. Çıkış/kapanış eski işlem kimliğini önce geçersiz kılıyor; geç sonuç ve finally yeni işlemin durumunu/kilidini bozamıyor. clearError işlem sürerken yüklemeyi silemiyor. Son derleme ve 644 JVM testi sıfır hatayla geçti; altı yeni test kontrollü coroutine kuyruğu ve geciken iptale dirençli yanıtları kapsıyor. SDK Task iptali/Auth listener ve kayıt profil hazırlığı uçtan uca kapanmadı. Sıradaki doğrulanmış kaynak hatası: parola sıfırlamada servis sonucu beklenmeden başarı ekranı gösterilmesi; sonra kayıt profili hazır olma ve Activity yönlendirme birleşimi. Ayrıntı: 20_KASIM_AUTH_ISLEM_KORUMASI.md.
## 20 Kasım Parola sıfırlamada erken başarı giderildi

İstek başlatılır başlatılmaz başarı gösterilmesi kaldırıldı. AuthViewModel servis tamamlanınca PasswordResetSent yayımlıyor; form yalnız bu durumda başarıya geçiyor. Beklemede alan/düğme kilitli; hatada adres korunarak yeniden deneme açık. IME Bitti ve düğme aynı boşluk/boş adres kontrolünü kullanıyor; gönderimde klavye kapanıyor. Son kaynakla 644 JVM ve tablette 6 form testi sıfır hatayla geçti. Yeni iki UI senaryosu büyük yazıda bekleme/hata/yeniden deneme/onay ve gerçek klavye akışını kapsıyor; canlı SDK e-posta gönderimi kabulü değildir. Sıradaki: kayıt profilinin hazırlanması, Auth listener ve Activity yönlendirme zamanlaması; sonra çıkış sonrası geciken SDK oturum değişimi ve form yeniden oluşturma. Ayrıntı: 20_KASIM_PAROLA_SIFIRLAMA_SONUC_AKISI.md.
## 23 Kasım Kayıt hazırlığı ve erken yönlendirme kaynağı düzeltildi

AuthViewModel currentUser artık SDK kullanıcısı yerine doğrulanmış Authenticated/UID/hazırlık durumunu kullanıyor; listener işlem ve yarım kayıt sırasında erken geçiş yayımlamıyor. RegistrationPreparation profil yazımı tamamlanana kadar kilitli; aynı oturumdaki profil hatasında mevcut hesapla retry yapıyor. Hesap oluşmadan hata, adres düzeltmeyi engellemiyor. Profil transaction/merge yazımı mevcut alanları ve createdAt değerini koruyor. Kayıt geri/sistem geri/giriş bağlantısı yarım oturumu iptal ediyor. Son kaynakla 653 JVM testi hatasız; dokuz yeni test üretim hazırlık sınıfının yerel coroutine akışını kapsıyor. Gerçek AuthViewModel/SDK/Activity ve transaction alan koruması kabulü kapanmadı. Sıradaki: demo Firebase ile birleşik yönlendirme/tek hesap/alan koruma testi; ardından süreç kapanmasında kalıcı hazırlık işareti ve geciken SDK oturum değişimi. Ayrıntı: 23_KASIM_KAYIT_HAZIRLIGI_VE_YONLENDIRME.md.
## 23 Kasım Kayıt hazırlığı gerçek SDK kabulü geçti

Üretim AuthViewModel'e internal SDK enjeksiyonu ve varsayılanı boş transaction öncesi test callback'i eklendi; public Application constructor korundu. Ayrı demo FirebaseApp/Auth/Firestore üzerinde gerçek Auth olayı sırasında Loading/currentUser=null, kontrollü hata sonrası Error/null, aynı UID ile tekrar deneme ve gerçek transaction sonrası Authenticated doğrulandı. Sunucu okumasında bio/interests/onboardingCompleted/createdAt korundu; ad/e-posta/updatedAt güncellendi. Samsung tablette tek özel SDK testi ve ardından 653 JVM testi hatasız; yeni üretim hatası yok. npm run test:android:registration komutu/README eklendi; emülatörler ve ADB reverse kapandı. Bu tam Activity/NavHost veya fiziksel ağ kesintisi kabulü değildir. Sıradaki: yeni belge/onboarding=false kişiselleştirme hedefi ve gerçek Activity geri/yenileme; süreç kapanmasında kalıcı kayıt işareti ve geç SDK oturum değişimi açık. Ayrıntı: 23_KASIM_KAYIT_GERCEK_SDK_KABULU.md.
## 24 Kasım Yeni hesap kişiselleştirme başlangıcı düzeltildi

Yeni NavController'ın doğrudan hava ekranından başlaması kişiselleştirme kontrolünü atlatabiliyordu. ACCOUNT_LOADING başlangıcı ve UID eşleşmeli AccountEntryRedirect eklendi; profil gelince onboarding durumuna göre hedef seçiliyor. İlk rota hava varsayımı kaldırıldı; bekleme/kişiselleştirmede sekmeler gizlendi, bildirim kapısı bekleme rotasını da engelliyor. Sekme/seyahat seçenekleri geçici graph başlangıcı yerine hava köküne bağlandı; ilk kişiselleştirme üst geri için güvenli çıkış eklendi. Son kaynakla 656 JVM + 5 Activity/NavHost testi hatasız. Gecikme/recreate, hata/retry/sistem geri, A–B ayrımı, sekme geri yığını ve ilk kişiselleştirme çıkışı geçti. KSP geçici önbelleği ve fixture rota gözlemi/Compose saat beklemesi test altyapısında düzeltildi. Fixture yerel StateFlow ve hedef işaretçileri kullanır; gerçek Auth/Profile SDK + tam ürün ekranları uçtan uca kapanmadı. Sıradaki: gerçek SDK/new-profile + bu navigasyonun birleşik Activity kabulü; ardından süreç kapanması/kalıcı kayıt hazırlığı ve geç SDK oturum değişimi. Soğuk deep link/bildirim ve manuel kişiselleştirme geri kabulü açık. Ayrıntı: 24_KASIM_HESAP_BASLANGIC_YONLENDIRMESI.md.
## 24 Kasım Kayıt ve gerçek kişiselleştirme birleşik kabulü geçti

Auth/Profile ViewModel + demo SDK + üretim PersonalizationScreen + ortak NavHost yönlendirmesi + gerçek QA DataStore debug Activity'de birleşti. Yeni profil onboarding=false oluştu; kayıt hazırlığı beklerken profil hazır olsa da yönlendirme kapalı kaldı. Gerçek recreate model örneklerini ve Meteoroloji seçimini korudu; form kaydı sunucuya, ProfileViewModel geri okumasına ve doğru UID yerel tercihlerine yansıdı, sonra hava hedefi açıldı. Yanlış UID/engel yerel yazıları değiştirmedi; signOut ve recreate sonrası geri yığını doğrulandı. ProfileViewModel'e internal writer enjeksiyonu, ThemeManager'a aynı korumalı eşlemeyi kullanan açık store/oturum overload'ı eklendi; üretim varsayılan yolu korundu. Son koşu 2 SDK/Activity + 656 JVM testi hatasız. Yeni üretim hatası yok. Giriş/hava gövdeleri işaretçi; tam WeatherPremiumActivity/süreç ölümü/bildirim/deep link kapanmadı. Sıradaki: kalıcı yarım kayıt ve süreç kapanması toparlanması; ardından geç SDK oturum değişimi ve kaydetme sürerken recreate/skip/manüel düzenleme kabulü. Ayrıntı: 24_KASIM_BIRLESIK_KAYIT_KISISELLESTIRME_KABULU.md.
## 24 Kasım Yarım kayıt kalıcılığı ve gerçek süreç toparlanması geçti

RegistrationPreparation rezervasyon/UID/ad/e-posta bilgisini atomik noBackup dosyasına taşıdı; parola/token yok. Üretim AuthViewModel açılışta yalnız eşleşen UID/e-posta oturumunda devam ediyor. Disk veya bozuk kayıt oturumu hazır saydırmıyor; UID'siz/farklı UID taslağı girişte yeni hesaba uygulanmıyor. Otomatik toparlanma yalnız eksik profil alanlarını dolduruyor, mevcut ad/e-posta/createdAt/tercihleri ve değişmeyen updatedAt değerini koruyor. Son kaynakla 666 JVM, 3 SDK senaryosu ve farklı PID'li prepare→force-stop→resume süreci hatasız geçti. Birleşik Activity ara koşuda zaman aşımı aldı; son tekrarlar geçti, kesin neden ayrıştırılmadı ve kararlılık kabulü açık. İlk cross-owner okuma reddi test beklentisi düzeltildi. Sıradaki: çıkış/iptal sonrası geciken SDK oturumunun yeniden açılma yarışı; ardından çevrimdışı toparlanma UX'i, tam launcher soğuk açılışı ve yavaş depolama/diğer kesinti noktaları. Önceki sürümün diske yazılmamış taslağı geri gelmez; tam ürün/mağaza kabulü kapanmadı. Ayrıntı: 24_KASIM_KALICI_KAYIT_TOPARLANMASI.md.
## 24 Kasım Çıkış sonrası geciken SDK girişi engellendi

SDK örneğine bağlı görev takibi ve atomik oturum günlüğü eklendi. Çıkış/iptal/ViewModel kapanması eski SDK sonucunu yetkilendirmiyor; eski görev temizlenmeden yeni giriş başlamıyor. Kayıt ad güncellemesi ve hesap silme yeniden giriş/reauthentication aynı korumaya bağlandı. 673 JVM + 4 yerel Firebase/tablet testi hatasız; yeni gerçek SDK testi çıkıştan sonra dönen A girişini temizleyip B girişini doğruladı. Canlı hesap/silme kullanılmadı. Sıradaki: bağımsız profil SDK güncellemesinin çıkış/A–B yarışı; ardından yeni oturum günlüğünün gerçek süreç kapanması, geç kayıt oluşturma ve silme reauthentication kesintileri. Önceki Activity zaman aşımı kök nedeni ve mağaza kabulü açık. Ayrıntı: 24_KASIM_GECIKEN_FIREBASE_OTURUMU.md.

## 24 Kasım Profil SDK güncellemesinin çıkış yarışı korundu

Bağımsız profil adı SDK güncellemesi AuthSessionFence görev takibine bağlandı. Normal profil kaydında kabul edilmiş oturum korunuyor; çıkış nesli geçersiz kılıyor, eski görev temizlenmeden yeni giriş başlamıyor. Yanlış UID ve yinelenen tamamlanma yeni hesabı yetkilendiremiyor/kapatamıyor. Üç yeni JVM testi ve gerçek SDK normal kayıt→iptal→çıkış→geç A güncellemesi→B giriş testi eklendi. Son kaynakla 676 JVM ve demo Firebase/tablet koşusu 5/5 hatasız. Tam profil formu/Firestore/yerel tercih birleşik yarışı açık. Sıradaki: yeni oturum günlüğü gerçek süreç kapanması; geç kayıt ve silme reauthentication yarışları. Ayrıntı: 24_KASIM_GECIKEN_FIREBASE_OTURUMU.md.

## 24 Kasım Kalıcı oturum gerçek süreçlerde doğrulandı

Yeni session:restart komutu accepted/pending/signed_out durumlarını dört ayrı QA süreç aşamasında doğruladı. Farklı PID, SDK önbelleğindeki aynı UID, otomatik yetki reddi ve açık B girişi geçti. Mevcut kayıt restart testi yeni atomik oturum dosyasına bağlandı; iki aşamada yarım kayıt→profil tamamlama→UID kabulü→çıkış doğrulandı. İki mantıksal senaryo/altı instrumentation aşaması hatasız; yeni üretim hatası yok. Önceki JVM tabanı 676/676; üretim Kotlin bu adımda değişmedi. Testler yalnız demo emülatör ve com.havamania QA paketinde çalıştı; tam launcher/güç kesintisi/uzak ağ kabulü değil. Sıradaki: iptal/çıkış sonrası geç SDK kayıt oluşturma; ardından hesap silme reauthentication yarışı ve birleşik profil formu yazıları. Önceki Activity zaman aşımı kök nedeni açık. Ayrıntı: 24_KASIM_GECIKEN_FIREBASE_OTURUMU.md.

## 24 Kasım İptal sonrası geciken kayıt SDK yanıtı doğrulandı

İki yeni demo SDK/tablet testi açık kayıt iptali ve ViewModel değişimi sonrasında geciken create sonucunu tamamlatıyor. Otomatik oturum ve eski taslak profil yazımı engellendi; önceki görev sırasında yeni SDK girişi başlamadı. Açık A girişinde UID'siz taslak temizlendi, B girişi ve profil alanları korundu. Son XML: 7 test, 0 failure/error/skip. Yeni üretim hatası yok; üretim kaynak değişmedi, önceki JVM tabanı 676/676. İptal SDK tarafından oluşturulmuş Auth hesabını otomatik silmez. ProfileViewModel ile açık giriş sonrası eksik profil kabulü ayrıca açık. Sıradaki: hesap silme reauthentication çıkış/geç yanıt yarışı; ardından birleşik profil formu yazıları. Önceki Activity zaman aşımı kök nedeni ve mağaza kabulü açık. Ayrıntı: 24_KASIM_GECIKEN_FIREBASE_OTURUMU.md.

## 24 Kasım Silme hazırlığında yanlış hesap seçimi engellendi

Servis kullanılabilirliği beklenirken auth.currentUser sonradan okunuyordu; başlangıçtaki hesap değişmişse yanlış kullanıcıyla hazırlık yapılabilirdi. Başlangıç kullanıcısı/e-posta sabitlendi; UID ve oturum nesli servis/token beklemelerinden sonra doğrulanıyor. Aynı UID ile çıkış/giriş eski niyeti canlandıramıyor. Token SDK görevleri ortak geç görev korumasına alındı. Beş yeni JVM testiyle toplam 681 hatasız; yeni demo reauthentication testi normal/yanlış UID/çıkış/geç yanıt/B girişi kontrolünü geçti. İlk cihaz paketinde eski kişiselleştirme recreate testi STOPPED→RESUMED zaman aşımı aldı; tablet kontrol anında kilitsizdi. Aynı kaynakla son tekrar 8/8 hatasız, ama aralıklı Activity sorununun kök nedeni açık. Tam manager HTTP/günlük/backend/cihaz temizliği kabulü değildir; canlı silme yapılmadı. Sıradaki: Activity recreate kararlılığı ve birleşik profil formu yazıları. Ayrıntı: 24_KASIM_GECIKEN_FIREBASE_OTURUMU.md.

## 24 Kasım Activity yenileme teşhisi ve arka plan kontrolü eklendi

Debug Activity yaşam döngüsü/odak izleri ve recreate hata bağlamı eklendi; ön plan yenileme öncesi Compose idle eşlemesi yapılıyor. Ön plandaki kontroller korunup CREATED→recreate→RESUMED seçim/aynı model kontrolü eklendi. Yeni entry-recreation komutu tek SDK/form senaryosunu üç kez çalıştırdı: üçü de 1/1 hatasız; toplam 12 recreate kontrolü geçti. Bu tekrarlar eski aralıklı STOPPED→RESUMED hatasını yeniden üretmedi, kesin neden ve kalıcı çözüm kabulü açık. Üretim akışı değişmedi; önceki JVM tabanı 681/681. Sıradaki: profil formunda Firestore/SDK/yerel tercih birleşik kayıt akışı; tam launcher ve Activity kararlılığı açık. Ayrıntı: 24_KASIM_GECIKEN_FIREBASE_OTURUMU.md.

## 24 Kasım Profil formu birleşik kayıt kabulü geçti

EditProfileScreen global repository yerine kendi ProfileViewModel profil durumunu okuyor; UID/profil hazır olmadan kayıt etkinleşmiyor. Yerel ad/biyografi yazma koruması yazıyı atladığında normal başarı dönmesi kaldırıldı; gerçek DataStore uygulaması doğrulanıyor. Üretim formu/ViewModel/SDK ve QA DataStore ile tek birleşik cihaz senaryosu geçti: sunucu sonrası SDK beklemesi, gerçek recreate, yerel I/O hatası, koruma reddi, tekrar deneme ve A→B sırasında kalan SDK/yerel yazıların durması. 681 JVM + 1 birleşik cihaz senaryosu hatasız. İlk test imzasındaki JUnit Unit türü düzeltildi. Snapshot yazıcısı bu açık kayıt yolunu ayırmak için devre dışı; tüm snapshot/launcher kabulü değildir. Uzakta tamamlanan yazı iptalde geri alınmaz. Sıradaki: süreç kapanmasında yarım profil kaydının uzlaştırılması ve çevrimdışı kayıt/geri dönüş; önceki aralıklı Activity kök nedeni açık. Ayrıntı: 24_KASIM_PROFIL_FORMU_KAYIT_BUTUNLUGU.md.

## 24 Kasım Onaylı profil süreç sonrası SDK ile uzlaştırıldı

Sunucuya yazılmış yeni profilin SDK adı eski kaldığında yeniden açılışta düzelmemesi giderildi. Ready artık serverConfirmed bilgisini taşır; önbellek/pending yazı SDK adını değiştiremez. Aynı hesapta onaylı geçerli ad SDK ile eşitlenir, eski taslak Firestore'a tekrar yazılmaz. Aktif kayıt ve sürmekte olan SDK göreviyle çakışma engellendi; otomatik Saved/geri çağrısı yok. Son kaynakla 685 JVM, iki PID'li süreç senaryosunun iki aşaması ve birleşik profil formu senaryosu hatasız. Gerçek disk önbelleğiyle Firestore çevrimdışı açılış, bağlantı sonrası eşitleme ve daha yeni sunucu adının korunması doğrulandı. SDK/Auth ağı kapatılmadı; tüm ağ kesintisi veya onaylanmamış offline yazı kabulü değil. Sıradaki: sunucuda henüz onaylanmamış çevrimdışı profil yazısının kabul/ret ve süreç toparlanması. Tam launcher, çok cihaz çakışması, periyodik arka plan tekrarları ve önceki Activity kök nedeni açık. Ayrıntı: 24_KASIM_PROFIL_FORMU_KAYIT_BUTUNLUGU.md.

## 24 Kasım Çevrimdışı profil kabul ve ret kontrolü geçti

Ready hasPendingWrites bilgisini taşır; onaysız yerel Firestore snapshot'ının kalıcı profil tercihlerine yazılması engellendi. Gerçek form/SDK/DataStore ve üretim kurallarıyla iki yeni test geçti: 20 saniye zaman aşımı sonrası geç kabul erken Saved/geri çağrısı üretmedi; kuralla ret onaylı ad/biyografiyi ve SDK adını korudu; iki durumda da açık yeniden deneme başarılıydı. İlk derlemede eksik annotationProcessors.json Gradle üreticisiyle yeniden oluşturuldu. İlk cihaz paketinde ret geçti, kabul başlangıç profilini beklerken zaman aşımı aldı; Compose saati ve snapshot bitiş sayacıyla eşlenen son tekrar 2/2 hatasız, ilk beklemenin kesin nedeni ayrıca kanıtlanmadı. Son kaynakla süreç toparlanma regresyonunun iki aşaması ve 685 JVM testi de geçti. Firestore ağı kapatıldı; tüm cihaz/Auth bağlantısı kesilmedi. Üretim kuralları değiştirilmedi, geçici işaret yalnız demo projede kullanıldı. Sıradaki: sunucu onayı bekleyen kayıtta süreç kapanması ve A–B değişimi; Activity/başlangıç kararlılığı ve mağaza kabulü açık. Ayrıntı: 24_KASIM_PROFIL_FORMU_KAYIT_BUTUNLUGU.md.

## 24 Kasım Bekleyen profil kuyruğu iki yeniden açılış ve A–B oturumunda korundu

Yeni pending-restart komutu tek senaryoyu üç PID'de prepare/resume/switchback aşamalarında doğruladı; üç aşama da OK (1 test). A'nın onaysız yazısı SQLite kuyruğunda kaldı; B'ye geçilip B olarak bağlanınca B sunucu/SDK/tercih alanları değişmedi. İkinci süreç sonrasında A'ya dönünce pending kayıt hâlâ bulundu ve A altında onaylandı; A/B createdAt ve B biyografisi korundu. Otomatik Saved yok. Yeni üretim hatası yok; yalnız test/runner/docs değişti, önceki JVM tabanı 685/685 bu tur tekrar koşulmadı. Tam launcher, bütün ağ kesintisi ve çok cihaz çakışması kabulü değil. Sıradaki: pending yazıyla süreç sonrası sunucu reddi ve oturum geçersizliği; aralıklı Activity/başlangıç kök nedenleri ve mağaza kapıları açık. Ayrıntı: 24_KASIM_PROFIL_FORMU_KAYIT_BUTUNLUGU.md.

## 24 Kasım Süreç sonrası pending profil reddi kalıcı olarak geri alındı

Yeni pending-reject komutu tek senaryoyu prepare/resume/verify olarak üç PID'de doğruladı; üçü de OK (1 test). Disk pending yazısı yeniden açılışta gerçek Firestore kural reddi aldı; kuyruk boşaldı ve cache onaylı eski profile döndü. SDK/yerel ad ve biyografi korundu, Saved üretilmedi. Erişim açılıp ikinci kez yeniden başlatılınca reddedilen yazı tekrar gönderilmedi; server createdAt=123 korundu. Yeni üretim hatası yok, yalnız test/runner/docs değişti; önceki JVM tabanı 685/685 bu tur tekrar koşulmadı. Bu Firestore erişim iptalidir; gerçek Auth disable/token revocation/silme veya tam UI kabulü değil. Sıradaki: sunucu taraflı Firebase Auth geçersizliği ve yeniden giriş/toparlanma. Önceki Activity/başlangıç kök nedenleri ve mağaza kapıları açık. Ayrıntı: 24_KASIM_PROFIL_FORMU_KAYIT_BUTUNLUGU.md.

## 24 Kasım Auth sunucu geçersizliği ve ön plana dönüş doğrulandı

Bağlantı uygunsa ilk görünüm/ön plana dönüşte reload ve zorunlu token yenileme eklendi. Kalıcı Auth hatası kullanıcı nesli doğrulanarak güvenli çıkışa dönüşür; geçici hata önbellek oturumunu korur. Eski doğrulama yeni hesabı kapatamaz. Başarılı doğrulama sonrasında bekleyen sunucu onaylı profil SDK uzlaştırması tekrar tetiklenir. Son kaynakla gerçek demo Auth disable/enable dahil 3 Auth cihaz testi, 8 kayıt SDK regresyonu ve 688 JVM testi hatasız geçti. Önceki aralıklı Activity kök nedeni açık. Sıradaki: gerçek refresh-token revocation/validSince ve backend check_revoked kabulü; canlı Firebase, tam launcher ve mağaza kapıları açık. Ayrıntı: [Auth ön plan raporu](24_KASIM_AUTH_ON_PLAN_DOGRULAMA.md).
## 24 Kasım Backend silinmiş Firebase kimliğinde 401 düzeltmesi

Mevcut check_revoked=True korundu. Firebase Admin UserNotFoundError artık yakalanıyor; silinmiş Firebase kullanıcısının korumalı endpoint erişimi sunucu hatası yerine 401 alıyor. Kontrollü SDK sınırıyla 12 kimlik/giriş ve 19 hesap erişimi/silme testi geçti (toplam 31). Gerçek token iptali/validSince entegrasyonu ve Android uçtan uca kabulü henüz kapanmadı; sıradaki adım olarak korunuyor. Canlı dağıtım yok. Ayrıntı: [Backend Firebase kimlik iptali raporu](24_KASIM_BACKEND_FIREBASE_KIMLIK_IPTALI.md).
## 24 Kasım Gerçek Auth emülatörü token iptali backend kabulü geçti

Yeni test:backend:auth-session komutu gerçek Admin SDK ve üretim backend kimlik zinciriyle üç senaryoyu geçti: revoke_refresh_tokens sonrası eski token 401; disable sonrası 401; delete sonrası 401. Açık yeniden giriş revoke/disable için aynı backend user_id ile 200 aldı; revoke edilen eski token hâlâ reddedildi. Yalnız demo loopback ve bellek SQLite kullanıldı, canlı işlem yok. Backend gerçek yerel iptal entegrasyonu tamamlandı; sıradaki Android refresh-token iptali sonrası ön plana dönüş/yerel durum kabulü. Önceki Activity kök nedeni ve mağaza kapıları açık. Ayrıntı: [Gerçek token iptali raporu](24_KASIM_GERCEK_TOKEN_IPTALI.md).
## Açık öncelikli görsel kabul: iç içe dikdörtgen ve tüm ürün tasarım bütünlüğü

Kullanıcının 24 Kasım tekrar bildirimi: dikdörtgen içinde dikdörtgen görünümü tamamen kapanmadı. Önceki ortak kart düzeltmeleri tüm ekranların kabulü sayılmaz. Tüm ekran, alt/üst menü, sekme, buton, diyalog, açılır alan ve rehber kartlarında gereksiz iç içe zemin/çerçeve taranacak; işlevsel gruplama korunarak fazladan yüzeyler kaldırılacak. Açık/koyu ve mevsimsel temalar, seçili/pasif/yükleme/hata/boş/dolu durumlar, telefon/tablet, büyük yazı, yatay görünüm ve klavye birlikte kontrol edilecek. Tipografi, büyük/küçük harf, yazım, boşluk, hizalama, kontrast ve tıklama hedefleri aynı turda incelenecek. Ekran/durum matrisi ve önce/sonra görsel kanıtı olmadan madde kapanmayacak. Token iptali kabulünden sonra bu kapsamın ekran envanteri ve öncelikli hava ekranı görsel turu yapılacak; kalan ekranlar tek tek takip edilecek.
## 24 Kasım Android gerçek refresh-token iptali kabulü geçti

Son kaynakla SM-T500 üzerinde 4/4 Auth testi sıfır hata/atlama ile geçti. validSince ile gerçek yerel iptal, ön plana dönüşte zorunlu token yenileme/çıkış, kalıcı signed_out, onaylı tercihlerin korunması, eski Saved/geri çağrısının engellenmesi ve açık girişle kendi pending profilinin toparlanması doğrulandı. Üretim değişikliği gerekmedi; fixture saat sınırı düzeltildi. Tam launcher/canlı Firebase ve aralıklı Activity kök nedeni açık. Ayrıntı: [Android token iptali raporu](24_KASIM_ANDROID_TOKEN_IPTALI.md). Sıradaki: [görsel bütünlük matrisi](GORSEL_BUTUNLUK_KABUL_MATRISI.md) üzerinden hava ekranı ve ortak kart/menü/butonlarda iç içe dikdörtgen incelemesi; tüm ekran/tema kapsamı tamamlanana kadar açık kalacak.
## 24 Kasım Hava detayları tek yüzey ve büyük yazı kabulü

Ölçümler/rüzgâr/güneş saatleri tek bölüm yüzeyinde toplandı; iç kart çerçeveleri kaldırıldı. Dar içerik/büyük yazıda tek sütun; tr-TR başlık dönüşümü ve güneş saati etiketleri düzeltildi. Görsel kontrolde bulunan soluk başlık/açıklamalar ortak textSecondary rengine eşitlendi. 688 JVM ve son renk kaynağıyla 3 cihaz testi geçti; açık/koyu görüntüler incelendi. Bu yalnız bileşen kabulü: tam hava ekranı, tüm tema/yatay/telefon ve diğer ekranlar açık. Sıradaki günlük/saatlik tahmin yüzeyleri ve menü/buton tüketicileri. Ayrıntı: [Hava detay raporu](24_KASIM_HAVA_DETAY_GORSEL_SADELESTIRME.md).
## 25 Kasım Tahmin kartları ve asistan gün sınırı düzeltildi

Günlük sabit satır/sütunlar dar/büyük yazıda esnetildi; saatlik karttaki yağış iç kutusu kaldırıldı ve yüzde metni tam içerik genişliğine yayıldı. Seçili renk ortak palete ve seçili semantiğe bağlandı. Gece yarısı JVM testlerinin yakaladığı cihaz günü/hava konumu günü uyuşmazlığı asistan fallback'te tek konum günü kullanılarak giderildi; iki sabit saatli regresyon eklendi. Son kaynakla 690 JVM ve 4 cihaz testi geçti; seçili açık/koyu görüntüler incelendi. İlk semantik ölçüm testi yanlış düğümü okuyordu; düzeltildi, kalan genişlik taşması üretimde giderildi. Bir koşum tablet kilidine takıldı; kilit açılınca tekrar geçti. Kapsam bileşen kabulü; geniş günlük dal, tam genişlet/daralt paneli, uzun saatlik liste ve tüm tema/menü/buton turu açık. Ayrıntı: [Tahmin yerleşimi ve gün sınırı](25_KASIM_TAHMIN_YERLESIM_VE_GUN_SINIRI.md). Push yok.
## 25 Kasım Tam tahmin listeleri ve geniş satır kabulü geçti

Genişlet/daralt eylemi ekstra iç kutudan standart en az 48 dp TextButton'a taşındı; açıklık rememberSaveable ile geri yükleniyor. Saatlik liste kimliği tam tarih-saat kullanır; iki günün aynı saatleri ayrı seçiliyor. Saatlik başlık ortak textSecondary rengine bağlandı. 690 JVM ve 7 cihaz testi hatasız; görsel kanıt eklenen aynı iki senaryo 2/2 tekrar geçti, geniş koyu satır ve büyük yazılı açık panel görüntüleri incelendi. Bu yeni iki ayrı sorun anlamına gelmez. Sıradaki üst/alt menüler ve ortak buton tüketicileri. Tam WeatherView/tüm mevsimsel temalar/fiziksel yatay telefon/TalkBack ve tüm ürün iç içe dikdörtgen maddesi açık. Ayrıntı: [Tam tahmin listeleri raporu](25_KASIM_TAM_TAHMIN_LISTELERI.md). Push yok.
## 25 Kasım Ortak üst/alt menü kabulü

Alt sekme sahipliği tam rota bölümüyle eşleniyor; sorgulu kök/güzergâh/asistan detayında doğru sekme seçiliyor. Etkin kök sekmeye yinelenen callback engellendi. Büyük yazıda menü etiketi tam sekme genişliğini kullanıyor; dört Türkçe etiket 320 dp/yüzde 200 yazıda tek satır kaldı. Dikdörtgen görünen blur parlama kaldırıldı. Büyük yazıda uzun üst başlık ayrı tam genişlik satırına taşındı; geri/hata kapatma hedefi 48 dp. İlk otomatik geçiş sonrası görsel sorunlar ayrıca düzeltilip güçlü assert'lerle doğrulandı. Son kaynakla 692 JVM + 4 cihaz testi hatasız, üç son görüntü incelendi. Tam NavHost ve tüm tüketiciler kabulü değil. Sıradaki profil/ayarlar özel menü/buton/iç yüzeyleri. Ayrıntı: [Ortak menü ve başlık raporu](25_KASIM_ORTAK_MENU_BASLIK.md). Genel tasarım maddesi açık, push yok.
## 25 Kasım Profil ilgi alanları ve ayar seçimleri kısmi kabulü

Ayar değerleri dar/büyük yazıda alt satıra taşındı. Tema/üslup satırı tek radyo eylemi ve kaydırma alanı kullanıyor. Profil kategori simge zemini/sayı rozeti sadeleştirildi, açıklama kesilmesi ve uzun ilgi etiketi taşması giderildi; seçili öğe okunabilir palet ve Checkbox semantiğiyle en az 48 dp. Gerçek kategori adlarıyla eşleşmeyen ulaşım/doğa öncelik filtresi düzeltildi; Motosiklet yazımı düzeltildi, kalıcı kimlik korundu. 692 JVM ve son genişlik kaynağıyla 6 cihaz testi geçti; üç açık/koyu/büyük yazı görüntüsü incelendi. Kapsam bileşen ve Compose restore kabulü; tam canlı profil/ayarlar, tüm tema/yatay/telefon/TalkBack açık. Sıradaki profil üst kimlik, istatistik ve Hakkımda alanları. Ayrıntı: [Profil/ayar görsel raporu](25_KASIM_PROFIL_AYAR_GORSEL.md). Ana iç içe dikdörtgen maddesi açık; push yok.
## 25 Kasım Profil kimliği, istatistik ve Hakkımda kısmi kabulü

Sürekli avatar parlama animasyonu kaldırıldı, uzun ad/Türkçe baş harfler ve istatistikler esnetildi. Dar/büyük yazıda istatistik/hızlı işlemler tek sütun ve 48 dp hedeflerle çalışıyor. Hakkımda başlığı/rozetleri ve örnek kartı sadeleştirildi; örnek metin tam, kayıt sırasında örnek eylemi yok, devre dışı editör iç zemini saydam. Analiz ayrıntı başlığı kesilmez. 692 JVM ve sekiz cihaz senaryosu geçti; iki görsel tekrar aynı senaryolardır. Son boş açıklama renk/metin düzeltmesi 1/1 kart tekrarıyla doğrulandı. Beş görsel incelendi; tam canlı profil kabulü değildir. Ayrıntı: [Profil kimlik/istatistik/Hakkımda](25_KASIM_PROFIL_KIMLIK_ISTATISTIK_HAKKIMDA.md). Genel tasarım/mağaza kapıları açık, push yok.

## Yeni açık içerik önceliği: kişilik ve rozet eşleşmeleri

Kaynak incelemesi: generateBadges yağmur kelimesini Kar Tutkunu etiketine bağlıyor; kar alt dizesi Ankara gibi yer adlarını da eşleyebilir. generateAiPersonality Türkçe fırtına/çocuk ve doğru motosiklet yazımlarını kaçırabilir. Bu tur kurallar değiştirilmedi; sıradaki yerel test/düzeltme bunlar, kelime sınırları ve olumsuz ifadeler. Kişiselleştirme akışının doğruluğu ayrı kabul edilecek. Diğer ekranların görsel matrisi, canlı Firebase/backend ve yayın hazırlıkları açık kalır.
## 25 Kasım Kişilik/rozet yanlış eşleşmeleri düzeltildi

İki UI dosyasındaki kurallar ProfileLabels.kt içinde toplandı. Kelime parçalarından yanlış rozet, yağmur/kar karışması, Türkçe yazım kaçırma ve olumsuz ifadelerin olumlu etikete dönüşmesi giderildi. Bilinmeyen metne Hava Analisti veya bilinmeyen kimlik sayısına uzmanlık verilmez. Bilinen seçili tercihler öncelikli; eski motorsiklet kimliği korunur. Hakkımda kartı gerçek ilgi kümesini alır ve metin/tercih değişiminde etiketleri yeniler. Eski kaynakta sekiz regresyon hatayı yeniden üretti. Son kaynakta 705 JVM + 10 cihaz senaryosu hatasız. Kurallı çıkarım sınırlıdır; belirsizlikte rozet vermeme ve seçili tercih önceliği raporda. Sıradaki asistan/rehber bağlamında gerçek kişiselleştirme ve kapalıyken filtreleme yerel kabulü. Diğer ekran görsel matrisi ve canlı yayın kapıları açık. [Etiket doğruluğu raporu](25_KASIM_PROFIL_ETIKET_DOGRULUGU.md). Push yok.
## 25 Kasım Asistan ve rehber kişiselleştirmesi — son doğrulama

Kalıcı izin/ilgi birlikte okunuyor; rehber mevcut deneyimleri seyahat amacı ve bilinen tercihlerle seçiyor. Fotoğraf/yürüyüş kimlikleri ve kapalı tercih davranışı düzeltildi. Android ve backend bilinen sağlık seçimlerini ayrı sağlık iznine bağlıyor; 95 yerel backend testi geçti. Son kaynakla 719 JVM + 2 izole tablet testi de hatasız geçti. [Kişiselleştirme raporu](25_KASIM_ASISTAN_REHBER_KISISELLESTIRME.md).

**Sıradaki açık yerel öncelik:** TravelAiHelper eksik hava alanlarını sıfır/20 derece/açık gibi varsayabiliyor ve tahmin yokken olumlu hava ifadesi üretebiliyor. Önce eksik veri regresyonları, sonra güvenli öneri düzeltmesi. Önceki tam ekran görsel matrisi (iç içe dikdörtgenler dahil), aralıklı Activity/profil kök nedenleri, canlı servisler ve yayın kapıları açık. Push yok.
## 25 Kasım Seyahat önerilerinde eksik veri güvenliği düzeltildi

Eksik veriden 20 derece/açık/uygun hava ve mevsimlik valiz çıkarımı kaldırıldı. Bilinen tehlikeler korunuyor, eksik alanlar belirtiliyor; yağış karşılaştırması null değerleri sıfır saymıyor. Sekiz yeni regresyonun beşi eski kodda sorunları yeniden üretti. Son kaynakla 727 JVM testi hatasız, QA APK derlemesi başarılı. Bu tur tablet görsel/canlı servis kabulü değil. [Eksik hava verisi raporu](25_KASIM_SEYAHAT_EKSIK_HAVA_VERISI.md).

Önceki kişiselleştirme raporunda sıraya alınan TravelAiHelper eksik alan varsayımları bu kapsamda kapandı. Sıradaki yerel inceleme rehber/takvim tüketicilerinin eski/kısmi analizleri etiketlemesi ve yenileme davranışı; kalan tam ekran görsel matrisi/iç içe dikdörtgenler, canlı servisler ve yayın kapıları açık. Push yapılmadı.
## 25 Kasım Rehber/takvim analiz yenileme durumu

Seyahat kartı ve rehber ortak metinle ilk yükleme, kayıtlı veriyle yenileme, kısmi/başarısız yenileme ve asistan hatasını ayırıyor; zaman damgası/önceki gün uyarısı korunuyor. Rehberin ayrı ortalama sıcaklıktan valiz hesabı kaldırıldı; ortak snapshot temelli güvenli öneri kullanılıyor. Son kaynakla 733 JVM +3 izole tablet senaryosu hatasız; yeni test eski hata/soğuk hazırlığının yeni snapshot ve durumla kalkmasını gerçek rehber bileşeninde doğruladı. Tam ağ/takvim/Activity akışı ve görsel matris kabulü değil. [Rapor](25_KASIM_REHBER_ANALIZ_YENILEME.md).

Sıradaki yerel iş: analiz özet/metrik tüketicilerinde geçersiz/eski sayısal veri ve kayıtlı analiz/snapshot tutarlılığı. Periyodik zaman etiketi güncellemesi, kalan iç içe dikdörtgen/görsel matris, canlı servisler ve yayın kapıları açık. Push yok.
## 25 Kasım Seyahat metriklerinin kaynak tutarlılığı

Kart/rehber kısa özet ve metrikleri ortak TripDisplayMetrics kaynağına bağlandı. Snapshot varsa eski analizden boşluk doldurulmaz; geçersiz sıcaklık/yüzde/skor bilinmeyen kalır, gerçek sıfır korunur. Bilinmeyen yağış nötr renkte; bilinmeyen skor kartta sıfır rozete dönüşmez. Snapshot olmayan eski tehlike özeti Kayıtlı analiz olarak korunur. Sekiz yeni JVM regresyonu; son toplam741 JVM +3 izole tablet senaryosu hatasız. [Rapor](25_KASIM_SEYAHAT_METRIK_TUTARLILIGI.md).

Sıradaki: geçmiş seyahat özeti ve diğer eski analiz tüketicilerinin eksik/NaN veriye dayanıklılığı. Tam ekran görsel matris/iç içe dikdörtgenler, canlı yenileme/senkronizasyon ve yayın kapıları açık. Push yok.
## 25 Kasım Geçmiş seyahat özetlerinde veri doğruluğu

Geçmiş özeti en yeni zaman damgalı analizden üretiliyor; boş açıklamalı sayısal veri korunuyor, NaN/sonsuz/sınır dışı sıcaklık ve yüzde/skor bilinmeyen kalıyor. Tahmin revizyonları gerçek sıcaklık uçları/günlük gözlem sayılmıyor; bilinmeyen skor sıfır değildir. Metin kayıtlı planlama tahmini ile gerçekleşen ölçümü ayırıyor. Yedi yeni regresyonun tamamı eski kodda hatayı üretti. Son kaynakla 748 JVM +1 gerçek geçmiş özet dialog testi geçti. [Rapor](25_KASIM_GECMIS_SEYAHAT_VERI_DOGRULUGU.md).

Sıradaki: eski kısa özet fallback'i ve diğer sayısal karşılaştırma tüketicileri. Geçmiş dialog büyük yazı/küçük ekran kaydırma ve görsel sadeleştirme açık matrise bağlıdır. Önceki tam ekran/tema/erişilebilirlik, canlı servis, aralıklı Activity/profil ve yayın kapıları açık. Push yok.
## 25 Kasım Kısa özet ve sayısal karşılaştırmalar

Eski kısa özet fallback'i bozuk sıcaklık/yüzdeyi bilinmeyen gösteriyor; kayıtlı açık uyarı metni korunuyor. Analiz ve bildirim karşılaştırmaları geçerli skor/yağış değerleriyle hesaplanıyor; skordan genel hava iyileşmesi veya yağıştan bulut azalması çıkarılmıyor. Bilinen yeni tehlike uyarısı korunuyor, daha eski gelen zaman damgalı kayıt değişim olarak sunulmuyor. Altı yeni JVM senaryosunun dördü eski kodda hatayı yeniden üretti. Son kaynakla754 JVM hatasız, QA APK derlemesi başarılı; cihaz testi bu tur yok. [Rapor](25_KASIM_KISA_OZET_KARSILASTIRMA.md).

Sıradaki: TravelNotificationWorker ekipman önerilerinde ayrı hava varsayımları ve sıcaklıktan güneş koruması çıkarımı. Bildirim teslim/tepsi/izin/kanal kabulü, görsel matris/iç içe dikdörtgenler, canlı servis ve yayın kapıları açık. Push yok.
## 25 Kasım Bildirim ekipman önerilerinin tutarlılığı

Worker bildirim verisi üretimi test edilebilir yordamda toplandı. Rehber ve bildirim ortak yağış/kar-don/sıcak/rüzgar/UV/sıcaklık farkı kurallarını kullanıyor. Eksik/geçersiz hava değerleri payload'a taşınmıyor; sıcaklık UV yerine geçmiyor, birleşik riskler korunuyor. Yedi yeni JVM senaryosunun altısı önceki davranışta hatayı üretti; son kaynakla761 JVM hatasız, QA APK derlemesi başarılı. Sistem tepsisi ve cihaz teslim kabulü bu tur yok. [Rapor](25_KASIM_BILDIRIM_EKIPMAN_TUTARLILIGI.md).

Sıradaki: generateNotificationText kısmi alanlarla null derece yazabiliyor ve seyahat dönemi tahminini Bugün hava diye adlandırabiliyor. Eksik veri ve dönem/gün ayrımı test/düzeltmesi açık. Diğer bildirim teslim/izin/kanal, görsel matris/iç içe dikdörtgenler, canlı servisler ve yayın kapıları açık. Push yok.
## 25 Kasım Bildirim metninde eksik veri ve dönem ayrımı

Metin üretimi ortak test edilebilir yordamda: kısmi sıcaklık null derece üretmiyor, geçerli tek alan korunuyor; seyahat dönemi tahmini Bugün hava ölçümü olarak sunulmuyor. Eksik veride hazır ve comparisonText varlığından değişiklik iddiası kaldırıldı. Gün/kalan süre/ongoing metni güncel snapshot konum tarihine bağlandı. Altı yeni JVM testinin beşi eski davranışta hatayı üretti; son kaynakla767 JVM hatasız, QA APK derlemesi başarılı. Fiziksel teslim/tepsi kabulü yok. [Rapor](25_KASIM_BILDIRIM_METIN_DOGRULUGU.md).

Sıradaki: cihaz saat dilimiyle üretilen günlük bildirim dateStr/anahtarı ve eventAt için konum günü/tekil teslim tutarlılığı. Diğer bildirim kanal/izin/teslim, görsel matris/iç içe dikdörtgenler, canlı servis ve yayın kapıları açık. Push yok.
## 25 Kasım Günlük seyahat bildiriminde konum günü

Günlük ID/tekrar anahtarı, gönderim takip tarihi, metin günü ve başlangıç eventAt geçerli snapshot konum saat dilimine bağlandı. Bilinmeyen saat diliminde cihaz tarihine sessiz dönüş yok; analiz sonrası kimlik yeniden hesaplanıyor. Yedi yeni JVM senaryosunun beşi eski hesapta hatayı üretti. Son kaynakla774 JVM +1 kalıcı Room cihaz testi hatasız: 20 eşzamanlı rezervasyonda tek kayıt, tamamlayıp yeniden açılışta aynı gün tekrar yok, yeni gün ve B kullanıcısı ayrı. Gerçek tepsi/Worker ağ kabulü değildir. Eski tarih alanının saat dilimi metadata eksikliği raporda açık. [Rapor](25_KASIM_GUNLUK_BILDIRIM_KONUM_GUNU.md).

Sıradaki: güzergâh bildiriminin cihaz saat dilimine dayanan günlük anahtarı ve hareket saati; çıkış/varış saat dilimi ayrımı incelenecek. Diğer bildirim teslim/izin/kanal, görsel matris/iç içe dikdörtgenler, canlı servis ve yayın kapıları açık. Push yok.
## 25 Kasım Güzergâh bildiriminde çıkış saati

Bildirim hareket anı çıkış koordinatından çözülen saat dilimiyle hesaplanıyor; günlük anahtar çıkış gününe, eventAt gerçek hareket anına bağlı. Aynı Instant 48 saat kontrolü ve rota ETA hesaplarına veriliyor. DST boşluğu/çift offset ve eksik saat diliminde cihaz/varış saati varsayımı yok. Çözüm kısa provider isteği, zaman aşımı ve mevcut sınırlı retry ile bağlı; iptal yayılır. Yedi saat regresyonunun tamamı ilk hesapta hata üretti; dört resolver testi eklendi. Son kaynakla785 JVM hatasız, QA APK derlemesi başarılı. Cihaz/canlı servis kabulü yok. [Rapor](25_KASIM_GUZERGAH_CIKIS_SAAT_DILIMI.md).

Sıradaki zorunlu devam: TravelRouteViewModel/TravelRouteWeatherScreen/TravelStatusResolver hâlâ cihaz saati varsayımı içeriyor. Ekran hareket anı, 48 saat kilidi, konuma göre saat etiketleri ve belirsiz saat hata durumu incelenecek. Bildirim düzeltmesi tüm güzergâh kabulü değildir. Görsel matris/iç içe dikdörtgenler, canlı servisler ve yayın kapıları açık. Push yok.
## 25 Kasım Güzergâh ekranında açık çıkış saati

ViewModel gerçek başlangıç noktasından saat dilimi çözüyor; yükleme/hata/yeniden çöz durumları var, bilinmeyen saatte analiz kilitli. UI/VM ortak 48 geçen saat politikasını kullanıyor, geçmiş gün çıkış bölgesine bağlı. Görünen ETA metinleri açık çıkış saat diliminde tarih-saat olarak sunuluyor; ara/varış yerel saati iddiası yok. Görünür yaşam döngüsünde en fazla30sn saat yenileniyor. Son793 JVM ve QA APK derlemesi geçti; 7 izole cihaz senaryosu da geçti (son VM başlangıç yükleme koruması sonrası yalnız JVM/derleme tekrarlandı). Tam canlı ViewModel/harita/ağ kabulü değildir. [Rapor](25_KASIM_GUZERGAH_EKRAN_CIKIS_SAATI.md).

Sıradaki: routeWeatherDisplayName cihaz saatinden gündüz/gece açıklaması türetebiliyor. DAO metaveri değişiminde gereksiz rota/saat çözümü, tam iptal/hesap değişimi ve ara/varışın kendi yerel saati ayrıca açık. Görsel matris/iç içe dikdörtgenler, canlı servis ve yayın kapıları korunuyor. Push yok.
## 25 Kasım Güzergâh gündüz/gece açıklaması

Saatlik is_day verisi tekil/toplu sağlayıcıdan aynı örnek idx ile rota noktasına taşınıyor; eksik/geçersiz değer bilinmeyen. Metin ve simge cihaz saatinden güneş/gece uydurmuyor, bilinen tehlike korunuyor. Resmî Open-Meteo doküman/şema desteği kontrol edildi; canlı yanıt kabulü ayrı. Son805 JVM +8 izole cihaz senaryosu hatasız; bir yeni cihaz testi metin/simge bilinmeyen→gece→gündüz geçişini doğruladı. [Rapor](25_KASIM_GUZERGAH_FAZ_VE_HESAPLAMA.md).

## 25 Kasım Gereksiz rota hesaplaması

RouteCalculationGate kullanıcı/seyahat/koordinat/yer etiketi/tarih/hareket girdilerini izliyor. Not, puan, bildirim takibi ve varış hava metaverisi güncellemeleri mevcut rota/analizi sıfırlamıyor; gerçek girdi değişimi ve açık Rotayı yenile yine hesaplıyor. İlk dokuz yeni regresyonun altısı eski davranışta hatayı üretti; son kapsam altı kapı+altı faz/provider JVM testidir. Gerçek HTTP sayacı, pil/profiler ve tam ViewModel entegrasyonu ölçülmedi. Aynı raporda sınırlar korunur; push yok.

Sıradaki: RouteWeatherProvider sayısal veri doğrulaması ve kuvvetli rüzgarın sürüş riski değerlendirmesinde atlanıp atlanmadığı. Ara/varışın kendi yerel saati, tam iptal/hesap değişimi, görsel matris/iç içe dikdörtgenler, canlı servisler ve yayın kapıları açık.
## 25 Kasım Rota sayısal doğruluğu

Tekil/toplu rota çözümü ortak doğrulamaya bağlandı; ayrı RouteForecastResponse/RouteHourlyDto null ölçümleri kabul ediyor. Eksik sıcaklık sıfır olmuyor, bilinen tehlike korunuyor; tamamen kullanılamaz örnek veri yoktur. Eksik kod/sıcaklık/yağış/rüzgar/hamle yeşil uygun sayılmaz; UI ve özet kısmi veriyi açıklıyor. İlk7 regresyonun tamamı eski kodda hatayı üretti. Son kaynakla820 JVM +9 izole cihaz senaryosu hatasız; gerçek risk Text çok satır/taşma kontrolü geçti. İlk cihaz ölçümü birleşik satırı okuyordu; gerçek Text seçilip güçlü assert'lerle yeniden geçti. [Rapor](25_KASIM_ROTA_SAYISAL_VERI_RUZGAR.md).

## 25 Kasım Rota rüzgar ve hamle riski

Saatlik wind_gusts_10m ve açık kmh birimi ekli; hız/hamle 39/62 km/sa uygulama ihtiyat bantlarıyla riske katılıyor. Birleşik kar/fırtına/rüzgar nedenleri korunuyor, tek satır uyarı kesilmesi kaldırıldı; DANGER metin rengi tutarlı. Resmî ölçek/alan kaynakları ve bu puanın resmî yol güvenliği garantisi olmadığı raporda. Canlı servis/tam ViewModel/harita/tepsi kabulü açık; push yok.

Sıradaki: güzergâh bildirim başlığı özet metni değişiminden hava değişti çıkarımı yapıyor; genel hava ekranı HourlyDto null ölçüm dizileri ayrıca incelenecek. Ara/varış yerel saati, tam hesap değişimi/iptal, görsel matris/iç içe dikdörtgenler, canlı servis ve yayın kapıları korunur.
## 25 Kasım Güzergâh bildirim başlığı

Özet metni farkı hava değişikliği kanıtı sayılmıyor. Başlık ilk veri/hazır, güncelleme ve boş yeni veri durumlarını saf ortak yordamda ayırıyor. Üç yeni başlık regresyonu eski davranışta hatayı üretti. [Rapor](25_KASIM_BASLIK_ANA_HAVA_NULL_OLCUMLER.md).

## 25 Kasım Ana hava saatlik null ölçümleri

Genel HourlyDto nullable dizi öğeleri ve boş saatlik nesneyi kabul ediyor; mapper geçersiz gerekli satırı indeksleri kaydırmadan atlıyor. Current ve komşu saatler korunuyor, bilinmeyen yüzde sıfıra çevrilmiyor, gerçek sıfır geçerli. İlk dört saatlik regresyon da eski davranışta hata üretti; sıfır kontrolü eklendi. Son kaynakla828 JVM +1 saatlik bileşen tablet testi hatasız; 14:00/18 derece görünümü, sahte sıfır olmaması ve doğru seçim callback'i geçti. Tam hava ekranı/tepsi/ağ kabulü değil. Aynı raporda sınırlar açık; push yok.

Sıradaki: DailyDto null ölçüm dizileri; ana WeatherMapper gündüz/gece ve saat dilimi varsayımları. Eksik saatlerin kapsam/yer tutucu gösterimi, rota ara/varış yerel saati, tam hesap/iptal, görsel matris/iç içe dikdörtgenler, canlı servisler ve yayın kapıları korunur.

## 25 Kasım Günlük null ölçümler

Günlük nullable ölçümler anlık havayı bozmuyor; geçerli günler özgün indekslerle korunuyor. Seyahat özeti eksik aralığı tam saymıyor. 838 JVM ve debug APK derlemesi başarılı. Yeni günlük bileşen cihaz testi hazır; tablet ADB üzerinde yok, fiziksel doğrulama açık. [Rapor](25_KASIM_GUNLUK_NULL_KONUM_ACIKLAMASI.md).

## 25 Kasım Ana hava açıklamalarında saat kaynağı

Mapper cihazın anlık saatini açıklamaya taşımıyor; sağlayıcı fazı veya ilgili güne ait doğrulanmış güneş aralığı kullanılıyor. Bilinmeyen faz nötr. Sıradaki: eksik/geçersiz timezone UTC varsayımı, eski UI faz yardımcıları, eksik tahmin kapsamının görünümü. Diğer görsel/hesap/servis/yayın kapıları açık; push yok.


## 26 Kasım Mapper bilinmeyen saat dilimi

Eksik timezone UTC olarak doldurulmuyor; mapper geçersiz/bilinmeyen konum zamanıyla Bugün veya güncel saat seçmiyor. 840 JVM, sıfır hata/atlama; debug APK başarılı. Tablet bağlı değil. [Rapor](26_KASIM_BILINMEYEN_SAAT_DILIMI.md). Sıradaki: eski ForecastTime.zone/localNow tüketicileri (önbellek, ViewModel/UI, asistan/öneri) ve eksik kapsam görünümü. Önceki görsel ve yayın kontrolleri korunuyor; push yok.


## 26 Kasım Önbellek konum günü

Boş/geçersiz saat dilimi aynı yerel gün sayılmıyor; önbellek güncel kabul edilmiyor, eski gün/saat seçimi bayrakları temizleniyor. Tarihli günlük kayıtlar korunuyor fakat Bugün işareti üretilmiyor. Bilinmeyen zamanla saat seçimi kapalı. 845 JVM ve debug APK başarılı. Repository yeniden ağ isteği regresyonu geçti. [Rapor](26_KASIM_ONBELLEK_KONUM_GUNU.md). Sıradaki: ViewModel ve WeatherView zaman seçimi, yerel asistan/öneri UTC tüketicileri. Fiziksel/görsel ve yayın kapıları korunur; push yok.


## 26 Kasım Hava ekranı başlangıç seçimi

Nullable seçim, doğrulanmış konum günü ve saatlik/günlük açıklama ayrımı uygulandı. Bilinmeyen bölgede otomatik tahmin seçimi yok; güncelleme etiketi sahte UTC saat göstermiyor. 851 JVM +7 SM-T500 cihaz testi hatasız; debug APK/test paketi derlendi. Önceki günlük null cihaz testi geçti. [Rapor](26_KASIM_HAVA_EKRANI_TAHMIN_SECIMI.md). Sıradaki: asistan/öneri UTC dönüşleri; hero dekorasyonunda nötr faz, gerçek Activity/ViewModel başlangıcı, eksik kapsam ve görsel/yayın kapıları açık. Push yok.


## 26 Kasım Yerel asistan konum tarihi

Bilinmeyen saat diliminde tarihli hava/yerel öneri üretilmiyor; açık yenileme uyarısı var. Hafta sonu aynı enjekte edilmiş konum gününü kullanıyor; ikinci sistem saati okuması kaldırıldı. Valiz gün kontrolü aynı tarih üzerinden. 856 JVM, sıfır hata/atlama; debug APK başarılı. [Rapor](26_KASIM_ASISTAN_KONUM_TARIHI.md). Sıradaki öncelik: eski yerel valiz yanıtının 20/15 derece ve sıfır yağış varsayımları, günlük minimumu gece gibi anlatması; ortak ekipman kurallarıyla birleştirme. Seyahat önerilerindeki cihaz tarihi, nötr hero dekorasyonu ve önceki görsel/canlı/yayın kapıları açık. Push yok.


## 26 Kasım Yerel valiz veri doğruluğu

Eksik 20/15 derece ve sıfır yağış varsayımları kaldırıldı; dönem minimumu gece/akşam diye sunulmuyor. Ekipman önerisi ortak travelWeatherPacking kurallarını kullanıyor. 7 regresyon eski kodda başarısızdı; son kaynakta 863 JVM, sıfır hata/atlama, debug APK başarılı. [Rapor](26_KASIM_YEREL_VALIZ_VERI_DOGRULUGU.md). Sıradaki: seyahat yanıtı/kartındaki cihaz tarihi ve dönem/bugün ifadeleri; snapshot güncellik/dönem/hedef eşleşmesi ve yerel valiz kişiselleştirme aktarımı açık. Diğer öneri sayı ayrıştırıcıları, hero dekorasyonu ve önceki görsel/canlı/yayın kapıları korunur. Push yok.


## 26 Kasım Seyahat önerisinde dönem ve hedef günü

Yerel seyahat yanıtı adayları kendi hedef saat dilimiyle süzüyor; bilinmeyen bölgeye sahip kayıt yok sayılmıyor. Çağrısız eski generateTravelRecommendation yordamı hedef günü/bitmiş plan/dönem anlatımı için düzeltildi, ekran kabulü sayılmadı. 7 yeni regresyon eski kodda başarısızdı; son kaynakta 870 JVM, sıfır hata/atlama; debug APK başarılı. [Rapor](26_KASIM_SEYAHAT_ONERI_DONEMI.md). Sıradaki: valiz aday seçimini hedef gününe bağlama; snapshot güncellik/dönem/hedef eşleşmesi. Diğer sayı ayrıştırıcıları, nötr hero, görsel/canlı/yayın kapıları korunur. Push yok.


## 26 Kasım Valiz hedef günü ve analiz zamanı

Valiz ve yerel seyahat plan seçimi ortak hedef günü yordamına bağlandı. Mevcut şehir hava/bölge verisi valizi engellemiyor. Bilinmeyen/eski/gelecek analiz zamanı valiz yanıtında açık; aynı gün kaydı canlı güncellik garantisi sayılmıyor. 7 regresyon eski kodda başarısızdı; son kaynakta 877 JVM, sıfır hata/atlama; debug APK başarılı. [Rapor](26_KASIM_VALIZ_HEDEF_GUNU_ANALIZ_ZAMANI.md). Sıradaki: snapshot kapsanan tarih aralığı/hedef metadata ve legacy/uyuşmazlık kontrolleri. Diğer kişiselleştirme, sayı ayrıştırma, hero, görsel/canlı/yayın kapıları korunur. Push yok.


## 26 Kasım Tahmin hedef/tarih bağı

Yeni snapshot plan/kullanıcı, hedef ve kapsanan günleri saklıyor. Üretim analiz yolu dolduruyor; valiz uyuşmayan veya legacy kayıttan doğrulanmış ölçüm/ekipman üretmiyor. 885 JVM +1 izole Room tablet testi hatasız; debug APK başarılı. [Rapor](26_KASIM_TAHMIN_HEDEF_TARIH_BAGI.md). Sıradaki: eşleşme kontrolünü diğer rehber/özet/bildirim tüketicilerine yayma. Ek kontrol: Room tarihlerinin systemDefault epoch dönüşünde cihaz bölgesi değişimi. Kişiselleştirme, hero, görsel/canlı/yayın kapıları korunur. Push yok.


## 26 Kasım Bildirim tahmin eşleşmesi

Bildirim payload ve Worker gönderim hazırlığı hedef/tarih/plan/kullanıcı eşleşmesi gerektiriyor. Eşleşmeyen önceki snapshot karşılaştırması ve ham eski analiz metni taşınmıyor. 7 regresyonun 6'sı eski davranışta başarısızdı; son kaynakta 892 JVM, sıfır hata/atlama; debug APK başarılı. [Rapor](26_KASIM_BILDIRIM_TAHMIN_ESLESMESI.md). Sıradaki: rehber/özet metrics ve packing tüketicileri. Worker/OS uçtan uca kabulü, eski bildirim payload'ları, Room bölge değişimi, görsel/canlı/yayın kapıları açık. Push yok.


## 26 Kasım Rehber ve özet tahmin eşleşmesi

Doğrulanmamış snapshot/ham eski analiz güncel metrik veya uyarı üretmiyor. Rehber metrik, özet ve valiz kontrolünü aynı forecastNow ile kullanıyor. 899 JVM +4 SM-T500 testi hatasız; APK/test paketi derlendi. Hedef değişiminde sıcaklık/puan/hava hazırlığı temizliği ve geçmiş detay korunması geçti. [Rapor](26_KASIM_REHBER_OZET_TAHMIN_ESLESMESI.md). Sıradaki: Room tarihlerinde cihaz saat dilimi değişimi. Eski bildirim payload'ları, çağrısız öneri, hero, kişiselleştirme ve önceki görsel/canlı/yayın kapıları açık. Push yok.


## 26 Kasım Seyahat tarih saklama / Room 24

ISO gün alanları ve Room 23→24 geçişi eklendi. Yeni kayıtlar ve sabitlenen legacy günler bölge değişiminde korunuyor; aynı eski uzak kayıt tekrarı da günü kaydırmıyor. Geçiş kuyruk sürümlerini/notları koruyor; Worker dönüşüm kopyaları kaldırıldı. İlk 4 birim ve ek tekrar-yükleme cihaz regresyonu hatayı doğruladı. Son kaynak: 908 JVM +10 tablet testi hatasız, debug APK başarılı. [Rapor](26_KASIM_SEYAHAT_TARIH_SAKLAMA.md). Orijinal bölgesi/metadata'sı kaybolmuş legacy tarihin özgün günü kesin çıkarılamaz; canlı çapraz sürüm ve takvim görsel kabulü açık. Sıradaki: hava önerilerinin sıcaklık metni ayrıştırıcıları. Önceki görsel/canlı/yayın kapıları korunur; push yok.


## 26 Kasım Öneri sıcaklık ayrıştırması

Rakam süzme ve eksik sıcaklığı 20 sayma kaldırıldı; ondalık/negatif/Celsius girdisi ortak doğrulanıyor. Kısa özet eksik/eski veri ve geceyi doğru sınırlıyor; bilinen kritik kodda aktivite/öncelik çelişkisi giderildi. 12 regresyonun güçlendirilmiş halinde 11'i eski kodda başarısızdı. Son kaynak: 920 JVM +1 kısa özet kartı tablet testi hatasız; debug APK başarılı. [Rapor](26_KASIM_ONERI_SICAKLIK_AYRISTIRMA.md). Sıradaki: hero güneş/ay dekorasyonunda bilinmeyen fazın nötr sunumu. Önceki tüm görsel/canlı/yayın ve legacy tarih sınırları korunur; push yok.


## 26 Kasım Hero nötr faz

Ana kart 06/18/öğlen varsayımı kullanmıyor; doğrulanmış sağlayıcı fazı, yoksa geçerli güneş aralığı/saat, yoksa nötr stil. Günlük/eskimiş/legacy Boolean güncel faz sayılmıyor. Gün batımı başlık/efekt çelişkisi giderildi. 930 JVM +1 gerçek kart tablet testi hatasız; APK derlendi. Dört açık/koyu/gece/gündüz QA görseli incelendi. [Rapor](26_KASIM_HAVA_KARTI_NOTR_FAZ.md). Sıradaki: canlı efekt/hareket azaltma tercihinin arka plana uygulanması; gündüz küçük ikon kontrastı. Büyük yazı/yatay/tüm tema ve iç içe dikdörtgen matrisi ile önceki canlı/yayın kapıları açık. Push yok.


## 26 Kasım Hava kartı hareket ve kontrast

Arka plan canlı efekt tercihini kullanıyor; sistem animasyon ölçeği Compose üzerinden okunuyor. Sıfır ölçekte giriş/paralaks devre dışı. Parlak gündüz ikonları ön plan renginde. 931 JVM testi ve debug APK başarılı. [Rapor](26_KASIM_HAVA_KARTI_HAREKET_KONTRAST.md). İki SM-T500 testi hatasız: tercih kapatıldıktan sonra arka plan sabitliği ve faz/tema geçişi geçti; sistem ayarı canlı değişimi ve görsel kabul açık. API dokümanındaki FCM 201/200, hava hız sınırı ve önceki yayın kapıları korunur. Push yok.


## 26 Kasım Gerçek pencere hareket ayarı kabulü

Sistem ölçeği 1→0→1 ve sıfır ölçekte Activity yeniden oluşturma izole gerçek pencerede geçti. Üç SM-T500 testi hatasız; önceki ayar geri yüklendi. Gündüz/gece kontrast görselleri incelendi. [Rapor](26_KASIM_HAVA_KARTI_HAREKET_KONTRAST.md). Sıradaki: güneş dekorasyonunun üst konum alanına yaklaşması/dar ekran yerleşimi; büyük yazı/yatay/tüm tema matrisi. API FCM 201/200, hava hız sınırı ve önceki canlı/yayın kapıları açık. Push yok.


## 26 Kasım Hava kartı dar ekran kabulü

Konum/bildirim alanları ayrıldı; büyük yazıda kart yüksekliği artıyor. İç metrik çerçevesi kaldırılıp satır kaydırma eklendi. Güneş/ay dekorasyonu kontrollerden ayrıldı; ilk görseldeki kesik disk de düzeltildi. Son kaynak 931 JVM +5 SM-T500 testi hatasız; iki son görsel incelendi. [Rapor](26_KASIM_HAVA_KARTI_DAR_EKRAN.md). Sıradaki FCM 201/200 uyuşmazlığı, sonra hava hız sınırı. Geniş/yatay/tüm hava-tema ve genel dikdörtgen matrisi ile önceki canlı/yayın kapıları açık. Push yok.


## 26 Kasım FCM 201 kayıt uyumu

İki Android gönderim yolu 200/201 yanıtlarını tam makbuz eşleşmesiyle kabul ediyor; 202/boş makbuz ve yanlış sahip kabul edilmiyor. Önce üç regresyon eski kodda başarısız oldu; düzeltme sonrası 933 JVM +8 backend testi hatasız, debug APK başarılı. [Rapor](26_KASIM_FCM_KAYIT_YANITI.md). Canlı FCM/protokol/teslimat kabulü açık. Sıradaki hava API hız sınırı parametreleri. Önceki görsel, Firebase/senkronizasyon/güvenlik ve yayın kapıları korunur. Push yok.


## 26 Kasım Hava API hız sınırı

İstemcinin max_requests/window_seconds ile kotayı değiştirmesi kapatıldı; OpenAPI/ref güncellendi. Sunucu 60/60 ortak IP kotası, monotonic süre, atomik thread kontrolü, sınırlı bellek ve Retry-After kullanıyor. Eski kodda üç regresyon başarısız; ilgili 11 test ve tam backend 267 test başarılı. PostgreSQL ortamı yok: 13 migration testi atlandı. [Rapor](26_KASIM_HAVA_API_HIZ_SINIRI.md). Sıradaki proxy IP güveni/çok worker ortak kota yapılandırması; önceki canlı FCM, Firebase/senkronizasyon, görsel ve yayın kapıları açık. Push yok.


## 26 Kasım Asistan platform yönlendirmesi / AAB 1.2

Tam selamlaşma dışındaki sorular izin kapısından sonra platforma gidiyor; yerel hava/tarih/şehir kestirmesi kaldırıldı. Hava bağlamı ve kimlikler korunuyor, platform hava araçlarını engelleyen bağlam metni ve izin açıklaması düzeltildi. Kaynak 3dec7be; 939 JVM testi, R8/kritik lint ve imzalı AAB başarılı. Paket/sürüm/minSdk ve beklenen 58:9C sertifikası dosyadan doğrulandı. [Rapor](26_KASIM_ASISTAN_PLATFORM_YONLENDIRME.md). Canlı platform konuşma/araç kabulü ve Play iç test açık; önceki proxy/ortak kota, Firebase, görsel ve yayın kapıları korunur.


## 26 Kasım Kullanıcı görselleri — üç açık kabul maddesi

1. İzmir–Balıkesir 203 km/1 sa 58 dk: iki saat altı normal ara nokta sayısı sıfırdı. 30 dakika–2 saat için bir ara hava kontrol noktası eklendi; regresyon testi hazırlanmıştır. Gerçek rota servis/geometri/ETA ve ekranda ara nokta kabulü henüz açık. Bu noktalar zorunlu sürüş molası değildir.
2. Seyahat planlayıcıda aynı dönem ortalaması/yağış özeti sıradaki seyahat, seyahat kartı, rehber özeti ve metriklerde tekrarlanıyor. Bilgi hiyerarşisi düzenlenecek; ayrıntı tek yerde, özet kısa tutulacak. Henüz düzeltilmedi.
3. Hava detaylarında kartları kaldırmak metrik ayrımını zayıflatmış; dev tek yüzey ve aşırı boşluk oluşmuş. Bağımsız metriklerin düzenli yüzey/ayraçları, dengeli boşlukları ve tema/telefon/tablet/büyük yazı kabulü yeniden ele alınacak. Henüz düzeltilmedi. Önceki tüm açık yayın kontrolleri korunur.
`nAra nokta düzeltmesi doğrulaması: RouteSamplerTest koşusu ve Kotlin derlemesi başarılı. Gerçek servis/ETA/ekran kabulü hâlâ açık; tasarım maddeleri henüz uygulanmadı. Push yapılmadı.
Seyahat özeti tekrarı: kartlarda sayısal dönem özeti yerine kısa analiz durumu gösteriliyor. Rehberde aynı sıcaklık/yağış cümlesi kaldırıldı, değerler metriklerde tek kez sunuluyor. Eski/eksik/eşleşmeyen veri uyarıları korunuyor. TripDisplayMetricsTest ve Kotlin derlemesi başarılı. Gerçek cihaz görsel kabulü açık. Sıradaki hava detaylarında metrik gruplaması. Push yapılmadı.
Hava detayları gruplaması: dev dış HavamaniaCard kaldırıldı; metrikler tek katmanlı ayrı yüzey ve sınırlarla ayrıldı. 130dp zorunlu minimum yükseklik kaldırıldı. Rüzgâr yazımı düzeltildi. assembleDebug geçti. Cihaz test paketi AiHistoryListDeviceTest ile mevcut AiHistoryCard/yardımcı arayüz uyuşmazlığında derlenemedi; hava görsel testleri ÇALIŞMADI. Sıradaki test derleme uyumunu çözmek ve açık/koyu/büyük yazı ekran görüntülerini doğrulamak. Hava metrik düzeni görsel olarak henüz onaylanmadı. Push yapılmadı.
Geçmiş test engeli giderildi: AiHistoryScreen yüklenme/hata/boş ayrımı, silmede işlem kilidi ve senkronizasyon/yeniden deneme uyarıları yeniden bağlandı; kartta ek iç padding kaldırılmış görünüm korundu. SM-T500 Android 12: AiHistoryListDeviceTest dört ve WeatherDetailsVisualDeviceTest iki test, toplam 6/6 hatasız/atlamasız. Güncel koyu-normal ve açık-yüzde200 görüntüleri .artifacts/weather-details-20261126 altında incelendi. Metrikler ayrı yüzeylerde, büyük yazı tek sütunda ve değerler okunabilir; uzun panel kaydırması testte geçti. Açık büyük yazı PNG ilk görünümü gösterir, alt güneş bölümü ekran dışında; erişim testte kaydırılarak doğrulandı. Tüm hava verileri, turuncu tema, telefon/tablet/yatay tam matris henüz kabul edilmedi. Sıradaki gerçek rota ara nokta/ETA ve seyahat özeti görsel kabulü ile kalan tema matrisi. Push yapılmadı.
Kişiselleştirme kategori yüzeyleri: iki akordeon türü glass/saydam/gölgeli karttan tek opak gölgesiz yüzeye geçirildi; açık bölüm kenarlıkla belirtiliyor. SM-T500 Sonbahar teması kapalı/açık kart ve ilgi seçimi cihaz testi geçti. .artifacts/personalization-20261126 görüntüleri incelendi: kapalı başlık iç şeridi görünmüyor. Açık kartın SEÇİLİ ilgi chipinde iç ton farkı hâlâ var; sıradaki ortak HavamaniaChip yüzeyi. Tüm kategoriler, telefon ve diğer temalar henüz görsel kabul değil. Bu düzeltme önceki 1.2/v5 AAB içinde yok; yeni paket henüz üretilmedi. Fotoğraf desteği platform şeması bekliyor. Push yapılmadı.
Seçili ilgi düğmesi yüzeyi: HavamaniaChip tek Material Surface ve açık seçili semantiğiyle düzenlendi; minimum 48dp, çok satırlı etiket, ortak kontrast paleti kullanıyor. Uygulama ve test paketi derlendi. Sonbahar görsel testi tablet SCREEN_STATE_OFF/showing=true olduğu için Compose arayüzüne erişemedi; TEST GEÇMEDİ, yeni görsel henüz incelenmedi. Kilit açma yanıtı bekleniyor. Diğer chip tüketicileri ve temalar kabulü açık. Push yapılmadı.
Takvim seçim kaydırması: görünür seçili günün yatay konumu korunuyor; ekran dışı tarih yalnız gerektiğinde animateScrollToItem ile görünür oluyor. İlk konum bugün; pencere dayanağı rememberSaveable ile saklanıyor. SM-T500 CalendarSelectionPositionDeviceTest geçti: 26 Kasım görünümünde 28 Kasım tıklamasının yatay konumu değişmedi; dış seçim 15 Haziran 2027 görünür/seçili oldu. İlk koşu kilit nedeniyle başarısızdı; kullanıcı kilidi açtıktan sonra tekrar başarılı. USB açık kalma ayarı finally içinde geri yüklendi. Gerçek Activity yeniden oluşturma ve elle kaydırma sonrası dönüş kabulü ayrıca açık. Yeni AAB ve push yapılmadı.
Takvim kaydırma restorasyonu: son konumlandırılan seçim günü rememberSaveable ile tutuluyor; aynı seçimle kompozisyon yeniden oluşunca elle kaydırılmış şerit eski seçime geri çekilmiyor. SM-T500 iki CalendarSelectionPositionDeviceTest geçti: görünür 28 Kasım seçimi yerinde, uzak tarih görünür; 26 Kasım seçili kalırken 11 Aralık görünümüne kaydırıp Compose saved-state restore sonrasında aynı yatay konum korundu. Bu StateRestorationTester kabulüdür; gerçek Activity recreate/rotation kabulü henüz ayrı açık. USB açık kalma ayarı finally içinde geri yüklendi. Önceki ortak chip görsel testi kilit nedeniyle hâlâ açık; fotoğraf sözleşmesi bekleniyor. Push/yeni AAB yok.
Seçili ilgi düğmesi son kabulü: kilit açıldıktan sonra PersonalizationSurfaceDeviceTest SM-T500 Android 12 üzerinde geçti; Sonbahar ilk kategori açma ve ilgi seçme doğrulandı. .artifacts/personalization-20261126/expanded-final.png ve collapsed-final.png gözle incelendi: seçili Meteoroloji düğmesinin iç dikdörtgen ton şeridi yok, tek yüzey. Kapalı kategori şeritsiz. Diğer kategoriler/temalar/büyük yazı ve ortak chip tüketicileri henüz tam kabul değildir. USB açık kalma ayarı finally ile eski değerine döndü. Önceki test kilit kaynaklı başarısızdı; bu başarılı koşu onu tamamlar. Yeni AAB/push yok. Fotoğraf şeması bekleniyor.
Kişiselleştirme kategori matrisi: PersonalizationSurfaceDeviceTest üç senaryo SM-T500 Android 12 üzerinde hatasız/atlamasız geçti. Sonbahar önceki seçim testi, açık tema 320dp yüzde200 yazı ve koyu tema 320dp normal yazı: InterestsData tüm kategorileri açıldı, ilk ilgi seçildi/seçim geri alındı, 48dp hedef ve yatay sınırlar doğrulandı. Bu koşuda yeni görseller gözle incelenmedi; tam görsel kabul değildir. İlk yeni testte kategori.id alanı hatası testte category.title ile düzeltildi; üretim kodu bu adımda değişmedi. Seyahat tarzı/hava hassasiyeti ayrı blokları, tüm tema/cihaz/yatay matris ve gerçek Activity kabulü açık. USB ayarı finally ile geri yüklendi. Fotoğraf API şeması bekleniyor. Push/yeni AAB yok.
Seyahat tarzı/hassasiyet bileşen kabulü: PersonalizationSurfaceDeviceTest toplam dört SM-T500 testi hatasız geçti. Yeni 320dp açık tema yüzde200 yazı senaryosunda PersonalizationAccordionItemSimple açıldı; tüm TRAVEL_STYLES etiketleri seçildi ve geri alındı; üretim PreferenceSwitch Yağmura Hassasım açıldı, disabled Rüzgâra anahtarı değişmedi. Rüzgâra yazımı düzeltildi; PreferenceSwitch test erişimi için internal yapıldı. Fixture seyahat seçeneklerini Column ile kurar; gerçek ekranın FlowRow yerleşimi ve tüm hassasiyet alanları/tam profil kaydı bu koşuda doğrulanmadı. Yeni görsel gözle inceleme yapılmadı. Önceki kategori üç testi de tekrar geçti. USB ayarı finally ile döndü. Canlı Firebase kaydı, tam ekran/Activity ve fotoğraf sözleşmesi açık. Push/yeni AAB yok.
Seyahat tarzı gerçek FlowRow kabulü: üretim ve cihaz fixture TravelStyleChoices ortak bileşenine taşındı; önceki Column test kopyası kaldırıldı. Yüzde200 yazı/320dp gerçek FlowRow içinde tüm seyahat tarzları seçilip geri alındı, yatay sınırlar geçti. Önceki kategori/hassasiyet regresyonlarıyla toplam dört SM-T500 testi hatasız/atlamasız. Yeni görsel gözle onayı, tam PersonalizationScreen profil yükleme/kaydetme ve Activity recreate hâlâ açık. Üretimdeki veri saklama/izin davranışı değiştirilmedi. USB ayarı geri yüklendi. Fotoğraf API sözleşmesi bekleniyor. Push/yeni AAB yok.
Kişiselleştirme editable/disabled tutarlılığı: HavamaniaChip enabled parametresi eklendi; ilgi kategorisi ve TravelStyleChoices üretim editable durumuna bağlandı. Önceden callback yazmıyordu fakat kontrol etkin görünüyordu; artık Surface disabled semantiği ve tıklama koruması var. SM-T500 PersonalizationSurfaceDeviceTest 5/5 hatasız/atlamasız: disabled ilgi/seyahat tıklamaları sıfır yazma; tekrar editable olunca iki callback; önceki seçim/büyük yazı testleri geçti. Tam ekran gerçek yükleme/kaydetme, disabled palet görsel kabulü ve canlı Firebase testi hâlâ açık. USB ayarı finally ile döndü. Fotoğraf sözleşmesi bekleniyor. Push/yeni AAB yok.
Kişiselleştirme izin koruma düzeltmesi: ProfileViewModel.updatePersonalization tüm PersonalizationProfile nesnesini varsayılan personalizationEnabled=true ile değiştiriyordu. Alan bazlı personalizationPreferenceUpdates kullanılıyor; aç/kapat izni ve bilinmeyen diğer profil alanları artık bu kayıtta değiştirilmez. İlgi/seyahat boş listeleri açık temizleme olarak yazılır, liste girdileri kopyalanır, kullanıcı ve zaman damgaları korunur. PersonalizationPreferenceUpdatesTest iki + PersonalizationSaveControllerTest dört, toplam altı yerel test ve Kotlin derlemesi başarılı. Canlı Firestore alan güncellemesi, mevcut/eski profil haritası üzerinde emulator ve tam ekran kayıt/yeniden açılış kabulü henüz açık. Bu adım gerçek sunucuya yazmadı. Push/yeni AAB yok; fotoğraf sözleşmesi bekleniyor.
Kişiselleştirme Firestore emülatör kabulü: uygulamanın gerçek rules dosyalarıyla demo-havamania-audit projesinde npm test 36/36 hatasız/atlamasız geçti. İki yeni Firebase JS SDK testi: Android helper alan adları kaynak dosyadan karşılaştırıldı; dotted update sonrası personalizationEnabled=false, gelecekteki profil alanı ve displayName korundu; boş ilgi listesi temizlendi. Eski profilde nested map oluşturuldu; başka kullanıcı ve silinmiş hesap yazıları reddedildi. Emülatörler koşu sonunda kapandı. Bu JS SDK/kurallar kabulüdür; Android SDK WeatherPreferences nesne serileştirmesi ve tam PersonalizationScreen kayıt/yeniden açılışı henüz ayrıca açık. Üretim veya canlı kullanıcı verisine yazılmadı; üretim kuralları değiştirilmedi. Push/yeni AAB yok; fotoğraf sözleşmesi bekleniyor.
Android Firestore tercih sözleşmesi: PersonalizationFirestoreDeviceTest SM-T500 Android 12 üzerinde yerel demo Auth/Firestore emülatörlerinde geçti (1 test). Gerçek personalizationPreferenceUpdates + WeatherPreferences nesnesi Android SDK ile yazıldı, Source.SERVER ile okundu ve PersonalizationProfile nesnesine dönüştürüldü. personalizationEnabled=false, bilinmeyen alan ve kök name korundu; rain/humidity booleanları doğru; eski profilde boş listeler/nested map oluştu ve opt-in alanı yazılmadı. Başka hesap yazısı PERMISSION_DENIED, asıl hesapta veri değişmemiş kaldı. Adlandırılmış FirebaseApp ve yalnız demo hesapları kullanıldı. Emülatörler ve bu koşunun ADB reverse eşlemeleri sonunda kapandı. Bu test tam ekran veya process-restart kabulü değildir; o kapsam açık. Canlı veriye yazılmadı. Push/yeni AAB yok; fotoğraf sözleşmesi bekleniyor.
Kişiselleştirme yeni Android istemcisinde yeniden yükleme: PersonalizationFirestoreDeviceTest yerel emülatörde tekrar geçti. Kayıt sonrası ikinci adlandırılmış FirebaseApp/yeniden giriş ve persistence kapalı Source.SERVER ile gerçek UserProfile/FirestorePersonalizationProfile modeli okundu. İlgi, seyahat tarzı, yağmur/nem hassasiyeti ve kök personalizationEnabled=false korundu. Önceki alan koruma/legacy/A-B red kontrolleri de aynı testte geçti. Ek üretim hatası çıkmadı; bu adım yalnız test kapsamını genişletti. İkinci SDK istemcisi ve emülatörler kapatıldı; canlı kullanıcıya yazılmadı. Bu yeni SDK istemcisi kabulüdür, gerçek process death veya tam PersonalizationScreen onComplete/kayıt navigasyonu kabulü değildir. Push/yeni AAB yok; fotoğraf sözleşmesi bekleniyor.
Kişiselleştirme ekran yeniden oluşturma kayıt koruması: DisposableEffect her disposal olayında kayıt denetleyicisini sıfırlıyordu. Activity.isChangingConfigurations durumunda reset atlanıyor; gerçek çıkış ve hesap reset davranışları korunuyor. ContextWrapper Activity çözümlemesi eklendi. PersonalizationSaveControllerTest yeni regresyonla beş + preference updates iki, toplam yedi yerel test ve Kotlin derlemesi geçti. Bekleyen kayıt configuration disposal sonrası Saved oluyor; gerçek çıkıştan sonra geç yanıt Idle durumunu değiştirmiyor. Bu politika/birim testidir; gerçek Activity.recreate ve tam ekran navigasyon kabulü ayrıca açık. Canlı kullanıcıya yazılmadı. Push/yeni AAB yok; fotoğraf sözleşmesi bekleniyor.

## 26 Kasım — V26-2 fotoğraf yükleme hata yönetimi (yerel doğrulama)

Sunucunun 404/405/501 veya 503 not_configured yanıtlarının cihaz bağlantı sorunu gibi gösterilmesi düzeltildi. Rıza güncellemesi, yoğunluk, kota, oturum/hesap silme, boyut/biçim ve hizmet hataları ayrılıyor; kodlar JSON alanından tam eşleşmeyle okunuyor. Sunucunun ham hata metni ve bozuk başarı yanıtlarının teknik içeriği kullanıcıya aktarılmıyor. Makbuz için tam UUID, izinli MIME ve 1–8 MB boyut doğrulanıyor.

Android testDebugUnitTest başarılı: 953 test, 0 hata/başarısızlık/atlama. Yeni 5 test hata sınıflaması, güvenli mesaj, makbuz doğrulama ve gerçek Retrofit istemcisiyle yalnız 127.0.0.1 üzerinde multipart/Bearer/sürüm başlığı ile bozuk yanıtı kapsıyor. Canlı Firebase/backend/model çağrısı yapılmadı.

**V26-2 açık:** Ekran görüntüsündeki canlı yükleme başarısızlığının gerçek HTTP kodu ve dağıtım/proxy/Auth/rıza nedeni henüz doğrulanmadı. Bu düzeltme canlı upload→ask kabulünün yerine geçmez. Mevcut dağıtılmış AAB bu kaynak değişikliklerini içermiyor. Sıradaki yerel iş V26-3 mevcut seyahat rehberinin varsayılan açılışı; V26-4 otomatik mevsim ve V26-5 tasarım/tekrarsız öneriler sırada korunuyor.

## 26 Kasım — V26-3 mevcut seyahatte otomatik rehber: kaynak ve yerel kabul

Seçili günün yaklaşanlar görünümündeki ilk mevcut seyahatin rehberi veriler geldiğinde otomatik açılıyor. Birden fazla seyahatte elle açılan rehber öncelikli; kapatınca diğer kayıt kendiliğinden açılmıyor. Kapatma bilgisi kayıt kimliğiyle ekran oturumunda tutuluyor; aynı verinin tekrar gelmesi ve tarih değiştirip dönme tercihi bozmuyor. Görünmeyen/silinen kayıt rehber olarak gösterilmiyor. Geçmiş/arşiv görünümünde otomatik açılış yok; elle açılabiliyor. Kaydetme başarısı ilgili rehberi açıkça açıyor. Seçim durumu session/editorUid ile sıfırlanıyor.

TravelGuideSelection üretim politikası için 7 yeni JVM regresyon testi geçti. testDebugUnitTest: toplam 960 test, 0 başarısızlık/hata/atlama; üretim Kotlin derlemesi geçti. Testler gecikmeli veri, kapatma/yenileme/tarih dönüşü, çoklu kayıt, görünürlük, geçmiş/arşiv, tekrar açma ve yeni durum nesnesinde tercih ayrımını kapsıyor. Yeni durum nesnesi testi gerçek Firebase A–B giriş testi değildir.

**V26-3 henüz tam kapanmadı:** Gerçek ekran üzerinde telefon/tablet, filtre/tarih/çoklu kayıt, geri düğmesi ve Activity yeniden oluşturma kabulü ayrıca açık. Bu tur cihaz testi veya canlı Firebase işlemi yapılmadı. Kaynak düzeltmesi mevcut teslim AAB içinde değil; push/yeni AAB üretilmedi. Sonraki yerel iş V26-4 otomatik mevsim seçeneği; V26-2 canlı aktarım ile V26-5 tasarım ve V26-6 veri/yönlendirme işleri korunuyor.

## 26 Kasım — V26-4 otomatik mevsim seçeneği: kaynak ve yerel kabul

Görünüm penceresindeki AUTO filtresi kaldırıldı; Otomatik (mevsime göre) seçeneği görünür. Mevcut ThemeViewModel/getTheme/saveTheme hesabın AUTO seçimini koruyan kayıt yolunu kullanmaya devam ediyor. Bu tur yeni bir kayıt şeması eklenmedi. HavamaniaTheme tarih gözlemi yalnız AUTO ve RESUMED durumunda çalışıyor; ön plana dönüşte tarihi hemen yeniden okuyor, açıkken dakikalık kontrol tarih/saat dilimi değişimini yakalıyor. Manuel mevsim/açık/koyu seçimleri mevsim çözümlemesinden etkilenmiyor. Mevsimler Türkiye/kuzey yarımküre takvimine göre ay bazlıdır; sistem açık/koyu tercihi anlamına gelmez.

Üretim Kotlin derlemesi ve testDebugUnitTest geçti: 964 test, 0 başarısızlık/hata/atlama. Yeni 4 regresyon testi 12 ayı, tüm manuel temaları, Kasım–Aralık sınırını ve yeniden başlatılan tarih akışının güncel tarihi ilk yayında okumasını kapsıyor. Bu akış testi gerçek Android lifecycle veya cihaz saat dilimi testi değildir.

**V26-4 cihaz kabulü açık:** Ayarlar üzerinden seçme, yeniden açılış/DataStore kalıcılığı, gerçek A–B hesap ayrımı, Activity/arka plan dönüşü, cihaz tarihi/saat dilimi değişimi ve büyük yazıda radyo/kaydırma görsel testi henüz bu tur çalıştırılmadı. Push/yeni AAB yok; mevcut teslim paketine bu değişiklik dahil değil. V26-3 cihaz kabulü ve V26-2 canlı fotoğraf aktarımı açık; sıradaki kaynak işi V26-5 asistan başlangıç tasarımı ve tekrarsız öneriler. V26-6 veri/yönlendirme kapsamı korunuyor.

## 26 Kasım — V26-5 asistan başlangıcı: ilk tasarım ve işlev düzeltmesi

Tekrarlanan FeatureCards/QuickSuggestions blokları kaldırıldı; tek Bir soruyla başla alanı eklendi. Üç farklı ihtiyaç doğrudan görünen soru metniyle gönderiliyor: dışarı çıkılacak saat, kıyafet ve yarının bugünle karşılaştırılması. Seyahat hava sorusu yalnız ilgili seyahat kartında kaldı; düğme Havasını sor olarak açıklandı. Koşulsuz Tercihlerin ve ilgi alanların kaydedildi bandı kaldırıldı. Karşılama çerçevesiz/kompakt; başlangıçta hava kartının ardından aynı bilgiyi tekrar eden TodaySummarySection çağrısı kaldırıldı (bileşenin ayrı testleri korunuyor). Uzun şehir/ilçe tek sarılabilir metinde; eski veride Son kaydedilen hava bilgisi uyarısı var. Öneriler tek yüzey/ayırıcılarla, satıra sarılabilen metin ve en az 56dp hedefle sunuluyor. Eski iki öneri bileşeni ve kullanılmayan başlangıç yardımcıları kaldırıldı.

964 JVM testi hatasız/atlamasız geçti. Cihaz testi önce eksik performScrollTo importuyla derlenemedi; düzeltildikten sonra yeni narrowLayoutKeepsDistinctSuggestionsClickableAtLargeFontScale SM-T500 Android 12 üzerinde 1/1 geçti. Gerçek üretim öneri bileşeni koyu tema/320dp/yüzde200 yazıda kaydırıldı; disabled durum ve üç sorunun doğru callback metni doğrulandı. Sahte callback kullanıldı; canlı model/Firebase çağrısı yok. USB açık kalma ayarı finally ile eski değerine döndürüldü.

**V26-5-Tasarım açık:** Tam ekran öncesi/sonrası görselleri bu tur gözle incelenmedi. Tüm temalar, geniş tablet/telefon/yatay/klavye, gerçek seyahat/hava kartı uzun metin, TalkBack ve tam gezinme kabulü hâlâ gerekli. Bu ilk sadeleştirme tüm premium tasarım paketinin tamamlandığı anlamına gelmez. Canlı fotoğraf V26-2, rehber/otomatik tema cihaz kabulleri V26-3/4 ve veriye dayalı eylemler V26-6 korunuyor. Yeni AAB/push yok.

## 26 Kasım — V26-5 hava/öneri bileşenleri: 12 tema-genişlik kontrolü

AssistantWeatherCard dar efektif genişlikte sıcaklık ve açıklamayı alt alta, geniş alanda açıklama ağırlıklı yan yana yerleştiriyor. Uzun şehir/mahalle ve hava açıklaması için alan sınırı korundu. Görsel incelemede 32sp sıcaklığın heroTemperature stilinden -5sp harf aralığını devraldığı görüldü; bu kartta 0sp yapıldı.

AssistantStarterLayoutDeviceTest SM-T500 Android 12 üzerinde son koşuda 1/1 geçti: tek test içinde LIGHT/DARK/SPRING/SUMMER/AUTUMN/WINTER × 320dp yüzde200 yazı / 760dp normal yazı = 12 birleşim. Gerçek üretim hava ve öneri bileşenleri sentetik uzun konum/açıklama/eksi sıcaklıkla ölçüldü; tüm metinler kaydırılarak görüntülendi, satır sınırları ve eksik satır kontrol edildi, toplam 36 öneri tıklaması doğrulandı. Canlı Firebase/model isteği yok.

İlk koşular hasVisualOverflow nedeniyle Hissedilen metninde başarısız oldu. Tanılama size.width=261, multiParagraph.width=384 gösterdi; paragrafın teklif edilen genişliği, daralan Text boyutuyla aynı değil. Bu yüzden önceki kesin kesilme yorumu doğrulanmış kök neden sayılmıyor. Son test gerçek satır sol/sağ sınırlarını ve paragraf yüksekliği/eksik satırı denetler, en fazla 1px ölçüm toleransı vardır. Başarısız denemeler başarılı son koşu yerine sayılmadı.

12 QA görüntüsü .artifacts/assistant-starter-20261126/starter-20261126 altında, karşılaştırma contact-sheet.png içinde. Açık 320 ve sonbahar 760 görüntüleri ayrı; tüm 12 görünüm karşılaştırma sayfasında gözle incelendi. Görseller sentetik bileşen fixture'ıdır; dar alan dışındaki boş tablet yüzeyi fixture sınırıdır. Son 0sp harf aralığı düzeltmesi SONRASINDA compileDebugKotlin geçti; cihaz matrisi/görseller bu son kozmetik düzeltmeden ÖNCEKİ kaynak sürümüne aittir. Bu tur JVM paketi yeniden çalıştırılmadı; önceki 964 sonucu yeni kaynak için yeni bir koşu olarak sunulmaz.

**Açık kabul:** Tam AiChatScreen karşılama/seyahat/izin/mesaj girişi/alt menü/klavye, gerçek yatay kullanım, TalkBack, gönderim ve tab dönüşü; son harf aralığının güncel APK görseli. V26-5 tümü kapanmadı. V26-2 canlı fotoğraf, V26-3/4 tam cihaz kabulü ve V26-6 sözleşmesi korunuyor. USB açık kalma ayarı son testte finally ile eski değerine döndü. Push/yeni AAB yok.

## 26 Kasım — V26-5 seyahat kartı ve sistem klavyesi

ActiveTripContextCard uzun seyahat adı/tarihi/düğmeyi tek satıra sıkıştırmak yerine efektif genişlik 400dp altındaysa düğmeyi alta alıyor. Başlık, konum ve tarih ayrı satırlarda; minimum düğme yüksekliği 48dp. Geniş alanda yatay düzen korunuyor. Üretim bileşeni internal erişimle doğrudan cihaz testine bağlandı; kopya kart yok.

SM-T500 Android 12 üzerinde tek son koşuda 4/4 test hatasız/atlamasız geçti: longTripCardKeepsItsActionUsableAtLargeFont (320dp yüzde200, uzun şehir/tarih, disabled durum ve tek callback, gerçek satır sınırları); themesAndWidthsKeepLongWeatherAndSuggestionsReadable (6 tema × 2 genişlik, 36 öneri tıklaması); systemKeyboardMovesTheSendButtonUpAndKeepsItUsable; landscapeSystemKeyboardKeepsTheSendButtonUsable. Son iki test gerçek sistem klavyesi/IME insets ve ChatInput üzerinde gönder düğmesinin yükselip metni callback'e vermesini doğrular. Bu koşu önceki sıcaklık 0sp harf aralığını da içeriyor. Güncel LIGHT-320 ve AUTUMN-760 görselleri .artifacts/assistant-starter-20261126/current altında alınıp gözle incelendi; rakamlar artık ayrışıyor. Seyahat kartı için bu tur ayrı görsel kaydedilmedi, otomatik ölçüm/işlev kabulü var.

Kapsam sınırı: Fixture üretim kart/öneri/ChatInput bileşenlerini kullanıyor; tam AiChatScreen ViewModel/Auth/izin penceresi ve dış alt menü birlikte kurulmadı. Gerçek asistan sekme dönüşü, in-flight istek, izin penceresiyle IME, TalkBack, seyahat kartının geniş/yatay görsel kabulü hâlâ açık. V26-5 tümü kapanmadı. Canlı hesap/model isteği yapılmadı. USB ayarı finally ile 0'a döndü. Yeni JVM koşusu yapılmadı; yeni AAB/push yok.

## 26 Kasım — İzin penceresi + sistem klavyesi ve gezinme regresyonu

Yeni consentOpenedWithSystemKeyboardKeepsDraftAndSendLockedUntilDismissed cihaz testi eklendi: gerçek sistem klavyesiyle ChatInput taslağı açılır, AssistantConsentDialog gösterilip Vazgeç ile kapanır; taslak aynı kalır, kapatma sırasında gönderim callback'i oluşmaz, sonrasında gönder düğmesi doğru taslağı iletir. Fixture görünür izin durumunu ChatInput photoControlsEnabled kilidine aynı şekilde bağlar. Bu test gerçek AiChatViewModel/rıza sunucusu değildir; açık modal arkasında fiziksel dokunma saldırısı veya sunucu yetkilendirmesi kabulü değildir.

SM-T500 Android 12 üzerinde tek koşuda 12/12 test geçti, 0 başarısızlık/atlama: yeni klavye-dialog testi + AssistantConsentInteractionDeviceTest 4 test + AccountEntryNavigationDeviceTest 7 test. Gerçek controller/dialog ve sahte gateway ile yeniden dene, işlem sürerken kapatma, geri çekmenin bekleyen durumunu koruma, başarılı tekrar ve hızlı bağlantı hatasında deneme sayısı doğrulandı. Navigasyon testleri gerçek alt menü/NavController, öneriden asistana girip Hava'ya dönüş ve Activity yeniden oluşturma/taslak korumasını kapsıyor; hedef ekran içerikleri izole fixture'dır. Canlı hesap/model çağrısı yapılmadı.

Bu tur yeni üretim hatası bulunmadı; yalnız test eklendi. Önceki navigasyon ve izin düzeltmeleri regresyondan geçti. Tam üretim AiChatScreen + Auth/gerçek geçmiş/yükleme/gönderim + dış alt menü birlikte uçtan uca kabulü hâlâ açık; bu sonuçla V26-1/5 tüm kapsamı kapanmaz. V26-2 canlı yükleme ve V26-3/4 tam cihaz kabulleri korunuyor. USB ayarı finally ile eski değerine döndü. Push/yeni AAB ve yeni JVM koşusu yapılmadı.

## 26 Kasım — V26-3 gerçek takvim/Room cihaz kabulü

TravelAutoGuideDeviceTest içine mevcut telefon rehberi ve aynı gün iki seyahatli tablet rehberi için 2 regresyon eklendi. Gerçek TravelPlannerScreen, TravelViewModel ve bellekte Room kullanılıyor; ağ çevrimdışı, geocoding ve rehber yenileme izole. Başlangıç guard Firebase oturumu olmadığını ve QA paketinin com.havamania olduğunu zorunlu tutuyor. Play com.havamania.mobile paketine bu koşuda kurulum yapılmadı. Yerel init-script androidComponents.finalizeDsl ile paket değiştirildi; BuildConfig APPLICATION_ID com.havamania olarak kurulumdan önce doğrulandı. İlk erken DSL denemesi kurulumdan önce durduruldu. Release applicationId kaynakta değiştirilmedi.

İlk gerçek ekran koşusunda tablet geçti; telefon yeniden açma adımında zaman aşımına uğradı. Telefon kapalı rehber kontrolünde şehir sloganını gösteriyor ve aynı slogan özet alanında bulunuyordu; test yanlış örneği hedefliyordu. Bu sonuç telefon rehberinin işlevsiz olduğunu tek başına kanıtlamaz. Ürün tutarsızlığı giderildi: telefon ve tablette kapalı kontrol Rehberi aç, açık kontrol Rehberi kapat diyor. Test görünür işlem metnini hedefliyor.

Son koşu SM-T500 Android 12: 2/2 geçti, 0 hata/başarısızlık/atlama. Her iki genişlikte mevcut rehber otomatik açıldı, elle kapandı, aynı kayıt Room üzerinden yenilendiğinde kapalı kaldı, tekrar açıldı; sistem geri düğmesi rehberi kapatıp takvimde bıraktı. Çoklu kayıtlı tablet senaryosunda kapatınca başka seyahat kendiliğinden açılmadı. Yeni kaynak Kotlin ve cihaz paketi derlemesinden geçti. Yeni JVM paketi bu tur çalıştırılmadı. Ekran görüntüsü/gerçek fiziksel telefon kabulü değildir: telefon düzeni tablette 390dp fixture ile çalıştı.

**V26-3 kalanlar:** Tarih/filtre gidip dönme gerçek ekran matrisi, silinen kayıt, geçmiş/arşiv, Activity yeniden oluşturma ve hesap değişimi kabulü hâlâ açık. Önceki yeni kayıt/duplikasyon testleri bu tur yeniden çalıştırılmadı. Canlı Firebase veya kullanıcı seyahatlerine yazılmadı. USB ayarı finally ile geri yüklendi. Test APK çıktısı şu an QA com.havamania paketidir; Play teslim dosyası olarak kullanılmamalıdır. Yeni AAB/push yok.

## 26 Kasım — V26-3 tarih/filtre dönüşü ve eksik tablet filtreleri

Gerçek takvim testinde telefon tarih/filtre senaryosu geçti, tablet Geçmiş kontrolünü bulamadı. Kaynak incelemesi tablet dalında filtre düğmelerinin hiç olmadığını doğruladı; bu yalnız test seçicisi hatası değildir. TravelPlannerScreen filtre satırı ortak composable lambda olarak çıkarıldı; hem telefon hem tablet aynı Yaklaşanlar/Geçmiş/Arşiv kontrollerini kullanıyor. Böylece tablet üzerinden geçmiş/arşiv listelerine erişim eklendi.

TravelPlannerComponents kartında, önceki Rehberi aç etiketine geçişten sonra artık kullanılmayan personality hesaplaması ve TravelGuideUpdates aboneliği kaldırıldı. NextTripHero ve gerçek RichTravelGuideView içindeki gerekli kişiselleştirilmiş rehber hesaplamaları korunuyor.

Son koşu SM-T500 Android 12, izole com.havamania QA paketi ve bellekte Room: 4/4 test geçti, 0 başarısızlık/atlama. Yeni phoneDateAndFilterRoundTripsRespectClosedGuide ve tabletDateAndFilterRoundTripsRespectClosedGuide seyahatsiz güne geçiş, tarihe dönüş, Geçmiş/Arşiv/Yaklaşanlar geçişi ve elle yeniden açmayı doğruladı; kapatılan rehber kendi kendine açılmadı. Önceki iki mevcut rehber/kapatma/Room yenileme/çoklu kayıt testi de aynı kaynakta yeniden geçti. İlk başarısız koşu yeni tablet erişim hatasını yakaladı, son başarılı koşudan ayrı tutuluyor. Üretim Kotlin ve cihaz paketi derlemeleri geçti; yeni JVM koşusu yapılmadı.

Telefon düzeni tablette 390dp fixture ile sınandı; fiziksel telefon, büyük yazıda yeni tablet filtre satırı, TalkBack ve filtrelerin görsel kabulü ayrıca açık. V26-3 Activity yeniden oluşturma, silinen kayıt ve gerçek hesap değişimi kabulü hâlâ açık. Canlı Firebase/seyahat verilerine yazılmadı. USB ayarı finally ile geri yüklendi. Varsayılan release paket adı değişmedi; mevcut debug APK çıktısı QA paketidir. Push/yeni AAB yok.

## 26 Kasım — V26-3 rehber tercihi kayıtlı ekran durumu

TravelPlannerScreen rehber durumu yalnız remember ile tutulduğu için kompozisyon yeniden kurulunca kaybolabiliyordu. rememberTravelGuideSelection eklendi: rememberSaveable/Saver yalnız owner, kapalı kayıt kimlikleri ve tercih edilen kimliği JSON olarak saklar; seyahat/rehber içerikleri saklanmaz. Restore başka owner veya bozuk veri görürse boş başlangıca döner. Aynı kullanıcıdaki etkin session değişimi eski seçimi sıfırlar; ilk 0→hazır session geçişi kayıtlı tercihi gereksiz silmez. Gerçek hesap değişimi cihaz kabulü bu politikadan ayrı açık.

Son koşuda testDebugUnitTest 966 test, 0 başarısızlık/hata/atlama; üretim Kotlin ve cihaz test paketi derlendi. Yeni iki JVM regresyonu aynı kullanıcıda kapalı/açık tercihleri geri yükleme, farklı kullanıcı ve bozuk kayıt reddini kapsar. SM-T500 Android 12, izole com.havamania ve bellek Room ile restoredPhoneScreenKeepsClosedGuide/restoredTabletScreenKeepsClosedGuide 2/2 geçti. Gerçek TravelPlannerScreen üzerinde StateRestorationTester ile önce kapalı durum geri yüklendi; sonra elle açma ve ikinci geri yüklemede açık kalma doğrulandı.

**Sınır:** StateRestorationTester Compose saved-instance-state kabulüdür; gerçek Activity.recreate, gerçek süreç ölümü veya Firebase A–B oturumu kabulü değildir. Seçili tarih/filtre restorasyonu ayrı ele alınmalı; bu tur rehber tercihi hedeflendi. Önceki dört tarih/filtre/Room yenileme testi bu tur yeniden çalıştırılmadı. Canlı Firebase/model/seyahat yazımı yok. USB ayarı finally ile geri yüklendi. Debug APK QA paketidir; Play paketi kaynakta değişmedi. Yeni AAB/push yok.

## 26 Kasım — V26-3 gerçek Activity yeniden oluşturma

Seçili tarih/filtre yalnız remember ile tutuluyordu; focusHandled da ekran yeniden kurulunca false olabildiğinden eski focusId son kullanıcı seçimini ezebilirdi. TravelPlannerSavedState eklendi: owner, ISO tarih, filtre ve tüketilen focusId rememberSaveable/Saver ile korunuyor. Başka owner, bozuk JSON veya geçersiz tarih varsayılan güvenli duruma dönüyor. Etkin session değişiminde seçim sıfırlanıyor; eski bildirim odağı aynı ekran geri yüklemesinde tekrar uygulanmıyor. Rehber seçimi önceki owner doğrulamalı kayıt yolunu kullanmaya devam ediyor.

Release dışında debug manifestinde exported=false TravelGuideRecreationTestActivity eklendi. Gerçek TravelPlannerScreen gösterilir; ViewModel test tarafından tutulur ve bellek Room ile Activity yeniden oluşturmaları arasında korunur. Üretim ViewModelProvider kapsamının/process death'in taklidi olduğu iddia edilmez; gerçek ActivityScenario.recreate çağrıları kullanıldı. QA paketi com.havamania ve Firebase oturumu yok guard'ları zorunlu; canlı hesap veya seyahat verisine yazılmadı.

Son koşu: 968 JVM testi, 0 hata/başarısızlık/atlama. İki yeni JVM testi aynı kullanıcıda tarih/filtre/focus restore ve yabancı/bozuk kayıt reddini kapsar. SM-T500 Android 12 üzerinde phoneActualRecreationKeepsGuideDateAndFilter ile tabletActualRecreationKeepsGuideDateAndFilter 2/2 geçti. Her senaryoda rehber kapatma → recreate, farklı tarih seçme → recreate, Geçmiş filtresi → recreate zinciri doğrulandı (toplam 6 gerçek yeniden oluşturma). Kapatılan rehber açılmadı, seçili gün ve seyahatsiz durum kaldı, son filtrede Bursa geçmiş kaydının işlem düğmesi korundu. Kaynak ve cihaz paketi derlemesi geçti.

**Açık kalanlar:** Gerçek süreç ölümü/Room diskiyle yeniden başlatma, gerçek Firebase A–B hesap değişimi, silinen hedef, manuel açık rehberle gerçek Activity kabulü ve tam yayın uygulaması gezinme testi. Compose StateRestorationTester ve bugünkü gerçek Activity kabulü ayrı kanıtlardır; V26-3 tüm kapsamı kapanmadı. Önceki test sınıflarının tamamı bu tur yeniden koşulmadı. USB ayarı finally ile geri yüklendi. Varsayılan Play paket adı değişmedi; mevcut debug çıktısı QA paketidir. Push/yeni AAB yok.

## 27 Kasım — V26-3 açık rehber ve silinen hedefin gerçek Activity kabulü

TravelGuideActivityRecreationDeviceTest iki senaryosu genişletildi. İlk rehber elle açıldıktan sonra ActivityScenario.recreate ile açık kaldığı doğrulandı. Geçmiş Bursa rehberi açılıp yeniden oluşturuldu; ardından gerçek seyahat menüsü → Sil → onay penceresi → Sil akışı çalıştırıldı. Yalnız in-memory Room içindeki legacy test kaydı hedeflendi. Rehber ve kayıt işlem düğmesi kayboldu, DAO kaydı null döndü; sonraki recreate sonrasında boş Geçmiş görünümü kaldı ve rehber geri gelmedi. Ankara test kaydı DAO üzerinden hâlâ mevcut doğrulandı.

SM-T500 Android 12, QA com.havamania paketinde son koşu 2/2 geçti; 0 hata/başarısızlık/atlama. Her telefon/tablet senaryosu 6 gerçek Activity yeniden oluşturma içerir, toplam 12. Telefon yerleşimi tablette 390dp ile sınandı. Üretim ekran, ViewModel, DAO ve silme kuyruğu kullanıldı; ViewModel test tarafından tutuluyor, veritabanı bellekte ve Firebase oturumu yok. Bu canlı Firebase silme veya süreç ölümü testi değildir. Üretim kodunda yeni hata bulunmadı; bu tur yalnız test kapsamı genişletildi. Yeni JVM koşusu yapılmadı; önceki 968 sonucu yeni koşu gibi sayılmıyor.

**Kalan:** Süreç ölümü/diskten açılış, gerçek Firebase A–B izolasyonu ve sunucu senkronizasyonu, tam yayın uygulamasında gezinme ve görsel/erişilebilirlik matrisi. Rehberin gerçek Activity açık/kapalı ve silinen hedef kabulleri artık bu kapsamda geçti; V26-3 tümü kapanmadı. USB ayarı finally ile geri yüklendi. Kullanıcı seyahatlerine/canlı servise dokunulmadı. Yeni AAB/push yok.

## 27 Kasım — V26-3 gerçek QA süreç ölümü ve diskten geri yükleme

Debug-only TravelGuideProcessDeathActivity eklendi: ayrı :guide_process_qa süreci, ayrı görev, DUMP izinli shell girişi ve özel guide-process-qa.db kullanır. Play paketi/üretim Room hedeflenmez. Firebase oturumu yok guard'ı var; gerçek TravelPlannerScreen/TravelViewModel yeniden oluşturulur. Model veya veritabanı bellekte tutulmaz. QA durum kaydı yalnız PID/restored/saved bayraklarını içerir. Test sonunda QA Activity kapatılır; Gradle QA kurulumunu temizler.

TravelGuideProcessDeathDeviceTest son koşu SM-T500 Android 12 üzerinde 1/1 geçti, 0 başarısızlık/atlama. Tek senaryoda iki gerçek çocuk süreç ölümü var: uygulama HOME ile arka plana alınır, onSaveInstanceState kaydı beklenir; süreç adı/PID doğrulanır ve ana instrumentation PID'sinden farklılığı denetlenir; aynı UID'den Process.killProcess yalnız QA çocuğunu kapatır, eski PID'nin kaybolması beklenir. Yeniden başlatmadan önce özel Room dosyası ayrı bağlantıyla okunur ve iki test seyahatinin kimlikleri doğrulanır. Mevcut AppTask öne getirilir; yeni PID ve savedInstanceState != null zorunludur. İlk döngüde kapalı rehber, ikinci döngüde Geçmiş filtresi/Bursa kaydı/açık rehber korundu.

Önceki başarısız denemeler test altyapısından kaynaklandı: shell/run-as kapatma girişimi eski PID'yi sonlandırmadı; süreç gerçekten kapatılıp geri geldikten sonra AccessibilityNodeInfo önbelleği eski Ankara ağacını döndürdü. QA ekran görüntüsünde Bursa/Geçmiş doğruydu. Son test node.refresh ile canlı düğümleri sorgular; disk okuması, PID değişimi ve restore bayrağı kontrolleri gevşetilmedi. Önceki başarısız koşular son başarılı kabul gibi sayılmıyor. Bu tur üretim kaynak davranışında yeni hata doğrulanmadı; debug/test altyapısı eklendi. Yeni JVM koşusu yok; önceki 968 sonucu yeniden koşulmuş sayılmaz.

**Kapsam sınırı:** Saklanan Android görevinin debug QA sürecinden geri gelmesi kabulüdür; force-stop, veriyi silme, yeni kurulum, fiziksel telefon, gerçek Firebase A–B hesabı ve canlı senkronizasyon kabulü değildir. Release imzalı tam uygulama kontrolü ayrıca açık. Yeni AAB/push yok. USB ayarı finally ile geri yüklendi.

- [ ] **V26-3-Tasarım / sıradaki — Tablet filtre satırında kelime bölünmesi.** .artifacts/guide-process-20261127/failure.png sentetik QA görselinde Yaklaşanlar etiketi dar sağ sütunda Yaklaşanla/r olarak bölünüyor. Filtreler artık işlevsel fakat yerleşim uyarlanmalı; telefon/tablet, yüzde200 yazı ve tüm filtrelerin erişilebilirliği kontrol edilmeli. Bu görüntü süreç veri kaybı kanıtı değildir; görselde Bursa geçmiş kaydı doğru görünür.

## 27 Kasım — Tablet filtre yazı bölünmesi düzeltmesi ve asistan kapsamı açıklaması

TravelFilterChoices ortak üretim bileşeni eklendi. Sabit üç eşit sütun yerine FlowRow, yazı ölçeğine göre minimum düğme genişliği ve 48dp hedef kullanılıyor. Dar sağ sütunda Yaklaşanlar kelimesi bölünmüyor; düğme bütünü alt satıra geçiyor. Telefon ve tablet aynı bileşeni kullanır.

Son SM-T500 Android 12 QA koşusu 3/3 geçti, 0 hata/başarısızlık/atlama: filtre bileşeni testi 6 tema × (280dp normal / 320dp yüzde200 / 760dp normal) = 18 birleşimde tek satır etiket, görünürlük, selected durumu ve minimum hedefi kontrol etti; 54 tıklama doğrulandı. Diğer 2 test gerçek TravelPlannerScreen tarih/filtre dönüşü ve kapalı rehber tercihini telefon/tablet yerleşiminde yeniden doğruladı. İlk derlemede test DpRect.height API kullanımı düzeltildi; son koşu başarılı. .artifacts/filters-20261127/tablet.png alınıp gözle incelendi: Yaklaşanlar tek satır, dar sütunda iki üst/tek alt düğme; diğer ekran tasarım paketleri bununla kapanmaz. Üretim Kotlin ve cihaz paketi derlendi; yeni JVM koşusu yok. Canlı servis/hesap verisine dokunulmadı; USB ayarı finally ile geri yüklendi. Push/yeni AAB yok.

Fotoğraf durumu kullanıcıya açıklandı: V26-2 kapanmadı. Seçim/hazırlık, makbuz/hata yönetimi ve yerel aktarım sözleşmesi testleri canlı upload 201 → attachment_id ile ask 200/modelde fotoğraf kabulü yerine geçmez. Canlı başarısızlığın kök nedeni hâlâ doğrulanmadı.

Güzergâh-asistan inceleme NOTU (yeni iş onayı değildir): AssistantClientContext şu an city/weather/weather_data/trips alanları taşır; kişiselleştirme açıksa en fazla 3 seyahatin şehir/tarih özeti eklenir. Ara rota noktaları, ETA/geçiş saatleri ve nokta-saat hava verileri gönderilmez. Bu yüzden mevcut kodun güzergâhı otomatik anlayıp bu ayrıntılara güvenilir yanıt verdiği söylenemez. Öneri: mevcut V26-6 veri/eylem kapsamının rota bağlamı ile genişletilmesi; seçili seyahat/rota sürümü, tahmini saatler/saat dilimi, doğrulanmış nokta-hava verisi, alternatif çıkışta yeniden hesaplama ve haritada ilgili noktayı açma. Kullanıcı açıklamaya göre karar vermek istedi; henüz yeni güzergâh entegrasyonu sıraya alınmadı veya uygulanmadı.

## 27 Kasım — V26-4 otomatik tema diyalog/DataStore ve gerçek Activity kabulü

Debug-only exported=false ThemeSelectionPersistenceTestActivity ve ThemeSelectionPersistenceDeviceTest eklendi. Gerçek ThemeSelectionDialog ve ThemeManager getTheme/saveTheme DataStore yolu kullanılır; fixture ThemeViewModel veya gerçek Firebase hesap geçişini kullanmaz. QA com.havamania ve oturum yok guard'ları var. İki rastgele qa-theme kullanıcı anahtarı oluşturulur; test sonunda yalnız bu iki app_theme anahtarı kaldırılır. Kullanıcı tercihleri/canlı servisler hedeflenmez.

SM-T500 Android 12 üzerinde 1/1 senaryo geçti; 0 başarısızlık/atlama. A başlangıç SUMMER, B LIGHT olarak hazırlanır; gerçek diyalogdan AUTO seçilir. Activity yeniden oluşturulunca DataStore koleksiyonu AUTO okur. Diyalog açıkken ikinci gerçek recreate sonrasında AUTO radyo seçimi korunur. DARK'a elle geçilir; B sentetik anahtarına geçişte LIGHT, A'ya dönüşte DARK okunur. DataStore'dan son bağımsız first() okumaları A DARK/B LIGHT doğrular. Yüzde200 yazıda yedi görünüm seçeneği kaydırılarak görüntülendi, Kapat çalıştı. Yeni üretim hatası çıkmadı; bu tur yalnız debug/test kapsamı eklendi. Üretim/debug ve test paketi derlemeleri geçti; yeni JVM koşusu yok.

**V26-4 kalanlar:** Gerçek ThemeViewModel/tam SettingsScreen + Firebase A–B oturumu, gerçek süreç ölümü, cihaz tarihi/saat dilimi ve arka plandan dönüşte mevsim değişimi, fiziksel telefon/yatay/görsel/TalkBack kabulü açık. Bu test sentetik DataStore anahtar ayrımıdır, gerçek hesap güvenlik testi değildir; mevsim çözümlemesinin önceki JVM testiyle karıştırılmamalı. USB ayarı finally ile geri yüklendi. Yeni AAB/push yok; debug çıktı QA paketidir. V26-2 canlı fotoğraf ve onaylı V26-6/V26-6-R işleri korunuyor.

## 27 Kasım — Öncelik 1 V26-2 fotoğraf: köprü tanısı ve gerçek yerel HTTP kodlama zinciri

Kullanıcı fotoğraf gönderememe sorununu diğer işlerin önüne aldı; GUNCEL_YAYIN_SIRASI başında ÖNCELİK 1 olarak kaydedildi. Yerel incelemede backend platform yükleme yanıtlarının 401/403, 404/405/501 ve 503 not_configured durumlarını genel unavailable altında topladığı görüldü. Mobildeki ayrıntılı hata mesajlarına gerçek neden ulaşmıyordu. Bu, canlı başarısızlığın kesin kök nedeni değildir; tanıyı kaybettiren doğrulanmış kaynak sorunudur.

ChatbotBridgeClient.upload artık platform kimlik reddini 503 bridge_auth_failed, eksik/yöntemi desteklenmeyen yükleme ucunu 503 upload_endpoint_unavailable, yayımlanmamış hizmeti 503 not_configured olarak güvenli mesajlarla ayırır. Ham platform metni/anahtar/URL/fotoğraf loglanmaz; tanı logları yalnız sabit açıklama ve HTTP kodu içerir. Platformun kimlik hatası Android'e Firebase 401 olarak iletilmez. Android AssistantPhotoHttp yeni kodlar için farklı mesajlar gösterir; oturuma yeniden giriş veya cihaz bağlantısını kontrol etme önerisi bu sunucu hatalarına atanmaz. Otomatik fotoğraf yükleme tekrarı eklenmedi.

Backend hedefli son koşu: test_photo_wire_flow.py, test_assistant_photos.py, test_chatbot_bridge.py, test_bridge_error_privacy.py toplam 71 passed. Ruff iki değişen Python dosyasında geçti. Yeni 6 hata regresyonu + 1 zincir testi var. Zincir testi gerçek FastAPI endpoint/HTTPX multipart kodlayıcısı/köprü istemcisi ve MockTransport platform kullanır: sunucuya ait user_id, consent_version, platform, app_version, MIME ve fotoğraf baytları ham istekten doğrulanır; upload 201 → attachment_id ile ask 200 → aynı request_id tekrarında tek sahte model çağrısı. Başka kullanıcının kimliği köprüye doğru taşınır ve sahte platform fotoğrafı reddeder. Bu gerçek Firebase veya canlı platform sahiplik kabulü değildir. Görsel fixture yalnız imza/bayt taşımasını sınar; gerçek model görüntü çözümleme/EXIF kabulü değildir. Autouse test koruması gerçek HTTP adaptörlerini yasaklar.

Android hedefli son koşu: AssistantPhotoHttpTest 6 + AssistantPhotoContractTest 5 = 11 geçti, 0 hata/başarısızlık/atlama; Kotlin derlemesi geçti. Yeni test üç sunucu kodunun gerçekten farklı tanı metni oluşturmasını, ham upstream metninin/giriş önerisinin/cihaz bağlantı suçlamasının bulunmamasını zorunlu tutar. Yeni tüm-JVM veya cihaz testi bu tur çalıştırılmadı; önceki 968 sonucu yeniden koşulmuş sayılmaz.

**Öncelik 1 açık — canlı kabul:** Güncel mobil/backend kaynaklarıyla gerçek /attachments dağıtımı, platform /upload ve yayın/anahtar/fotoğraf ayarı, oturum/rıza, upload 201 ardından aynı kullanıcı attachment_id ile ask 200 ve model/panelde fotoğraf doğrulanmalı. Mevcut daha önceki yalnız yerel test tercihi nedeniyle canlı fotoğraf/model isteği yapılmadı. Canlı hatanın hangi HTTP kodundan çıktığı hâlâ bilinmiyor. Bu kaynak değişiklikleri henüz yeni AAB veya backend dağıtımı olarak teslim edilmedi; push/AAB/deploy yok. Yerel tanı düzeltmesi fotoğraf sorununun tümü çözüldü anlamına gelmez.

## 27 Kasım — Öncelik 1 fotoğraf: canlı uçta 404 doğrulandı

Kullanıcı mevcut hesabıyla fotoğraf canlı doğrulamasına izin verdi; önceki yalnız yerel sınırı bu iş için kaldırıldı. Mevcut hesapta oturum/rıza değişikliği veya fotoğraf/model isteği henüz yapılmadı. Kimlik bilgisi ve dosya içermeyen kontroller iki kez aynı sonucu verdi: GET https://api.havamania.com/health 200; GET /v1/chatbot/consent 401; POST /v1/chatbot/attachments 404, standart JSON detail=Not Found. Güvenli zaman damgalı kayıt .artifacts/photo-live-20261127/endpoint-check.json içinde. OpenAPI isteği de 404 verdi; üretimde doküman kapalı olabileceğinden tek başına hata sayılmadı.

Kaynakta /v1/chatbot/attachments route kayıtlı ve aynı auth bağımlılığını kullanıyor. Yeni test_photo_route_is_registered_and_requires_authentication yerel anonim POST isteğinin 401 döndüğünü doğruluyor; canlı 404 yerel kaynakla uyuşmuyor ve dağıtım/proxy yönlendirmesi incelenmeli. Bu gözlem platformun /upload ucunun hazır olduğunu veya geçerli hesapla upload sonucunu kanıtlamaz. Android fotoğraf hazırlama hatası olarak kapatılmamalı. Son hedefli backend koşusu 72 passed; yeni anonim route testi dahil, gerçek HTTP yasaklı yerel testler. Yeni Android koşusu bu tur yapılmadı.

Bağlı tablette com.havamania/com.havamania.mobile paketi bulunmadı; kullanıcı hesabı cihazdan kullanılmadı. Bilgisayarda SSH istemcisi var, kayıtlı .ssh/config yok. Kullanıcı canlı sunucuda Docker/SSH kullandığını belirtti; sunucu adresi/kullanıcı/port bilgisi henüz sağlanmadı. Gönderilen Docker Desktop görüntüsü ve docker ps -a, yerel backend/postgres konteynerlerinin durmuş olduğunu doğruladı. Buna rağmen API health 200 döndüğünden bu durmuş yerel konteynerler mevcut canlı API'yi sunmuyor. Yerel konteynerler başlatılmadı, sunucuda işlem/deploy yapılmadı.

**Sonraki gerekli adım:** Canlı sunucunun SSH bağlantısını belirleyip çalışan backend imajı/kod sürümü ve proxy yolunu salt okunur kontrol et; hazır fotoğraf route'unu içeren sürümün dağıtımını doğrula/düzelt. Yükleme ucu mevcut olduğunda mevcut hesabın izniyle fotoğraf → receipt → ask/model kabulüne geç. Sunucu adresi mevcut hizmet panelindeki Sunucular/VPS/Bağlantı/SSH bölümünden veya kurulumu yapan ekipten alınmalı; şifre/özel anahtar sohbetten istenmedi. Bu bir erişim bilgisi eksiğidir; fotoğraf maddesi öncelik 1 ve açık kalır. Push/AAB/deploy yok.

## 27 Kasım — Öncelik 1 fotoğraf: dağıtım kontrolü ve üretim bağımlılığı

Canlı kimliksiz/dosyasız kontrol tekrarlandı: health 200, consent 401, attachments POST 404. Sunucu erişimi/dağıtım bağlantısı hâlâ sağlanmadığından canlı imaj veya proxy değiştirilmedi. Kullanıcının mevcut hesabıyla test izni korunuyor; henüz hesaptan fotoğraf/model isteği gönderilmedi.

app.photo_deployment_check CLI modülü eklendi. Yalnız GET /health, GET /v1/chatbot/consent ve boş POST /v1/chatbot/attachments gönderir; beklenen durumlar 200/401/401. Kimlik, dosya, soru, köprü anahtarı göndermez; yönlendirme izlemez, yanıt gövdesini okumaz. Bağlantı hatasının yalnız sınıfı raporlanır. HTTPS servis kökü veya HTTP loopback kabul edilir; kullanıcı bilgisi/query/fragment/path içeren kökler reddedilir. routing_ok yanlışsa çıkış kodu 1 olur. Bu kontrol yetkili fotoğraf yüklemesi yerine geçmez ve üretimde otomatik zamanlanmadı.

Üretim Dockerfile pip install . kullanırken httpx yalnız pyproject dev extras içinde kalmıştı; köprü çalışma zamanında httpx import ediyor. httpx sürüm aralığı gereksinim dosyasıyla aynı olacak şekilde runtime dependencies'e taşındı. Bu eksiklik transitive kuruluma bağımlılık yaratıyordu; canlı 404'ün kesin sebebi olduğu iddia edilmez. requirements.txt zaten httpx içeriyordu ve değiştirilmedi.

Son yerel hedefli backend koşusu 86 passed: 14 yeni dağıtım kontrol testi + önceki 72 fotoğraf/köprü testi. Gerçek ağ adaptörleri yerel testlerde yasaklıdır. Yeni modül/test Ruff kontrolünden geçti; pip check No broken requirements found. Bu, temiz üretim konteyneri kurulumu veya yeni imaj kabulü değildir; mevcut yerel ortamın bağımlılık kontrolüdür. Android kaynak/testi bu tur değiştirilmedi.

Yeni CLI canlı adreste ayrıca çalıştırıldı; routing_ok=false, attachments=404 ve exit code 1 verdi. Güvenli çıktı .artifacts/photo-live-20261127/deployment-check.json içinde. Bu beklenen dağıtım engelidir, başarılı canlı fotoğraf kabulü değildir. Sunucu ekibine aktarılabilir docs/FOTOGRAF_CANLI_DAGITIM_KONTROLU.md hazır: iç konteyner 127.0.0.1:8000 ve dış API karşılaştırması, route kaydı, beklenen yanıtlar ve son upload/ask kabulü açıklanıyor. Gerçek sunucunun servis/compose/imaj bilgisi bilinmediği için doğrulanmamış restart/deploy/migration komutu uygulanmadı. Fotoğraf ÖNCELİK 1 açık; yeni AAB/push/deploy yok.


## 27 Kasım — V26-6 ön koşulu: asistan seyahat verisinin güncel kalması

AiChatViewModel seyahatleri yalnız Auth callback sırasında getUserTravelPlans ile bir kez okuyordu. Takvimde oluşturma/düzenleme/arşivleme/silme sonrasında aynı ViewModel açık kaldığında asistan kartı ve assistantClientContext eski listeyi kullanabiliyordu. Tek seferlik okuma yerine UID kapsamlı Room getAllTravelPlansFlow gözlemi eklendi. Üretim observeAssistantTravels akışı demo/arşiv/geçmiş ve başka UID kayıtlarını dışlar; başlangıç tarihi ve kimlikle kararlı sıralar. DB gözlem hatasında eski bağlam boşaltılır; iptal hataları yutulmaz. AccountTaskScope reset/close mevcut gözlemciyi iptal eder; her yayın öncesi ensureOwner kontrol edilir.

Asistan ekranı yalnız RESUMED durumunda calendarDateChanges toplar: ön plana gelişte tarih hemen, açıkken dakikada bir yeniden okunur. Room akışı bu tarih ile birleştirilir; veritabanına yazma olmadan süresi biten seyahat listeden çıkar. Yeni ağ isteği veya uzak veri yazımı eklenmedi. Bu dakika aralıklı tarih kontrolü milisaniyesinde gece yarısı garantisi değildir.

Son testDebugUnitTest sonucu: 973 test, 0 başarısızlık/hata/atlama. Yeni AssistantTravelsTest içinde 4 test; oluşturma/düzenleme/arşivleme/silme yayınları, gün geçişi ve devam eden seyahat, yabancı UID/demo/geçmiş dışlama ve kararlı sıra, AccountTaskScope ile A gözlemcisinin iptali/B listesine geçiş. Testler üretim akışını sentetik StateFlow ve tarih girdileriyle çalıştırır; gerçek Room/Firebase A–B oturumu veya tam AiChatScreen cihaz kabulü değildir. Üretim Kotlin derlemesi geçti. İlk derlemede eksik repeatOnLifecycle importu düzeltildi; son koşu başarılı. Diff whitespace kontrolü geçti.

Açık kalan kabul: gerçek takvimde kayıt değiştirip aynı asistan ekranına dönüş; silinen kaydın kart/istek bağlamında kalmaması; gerçek cihaz lifecycle/tarih/saat dilimi ve Firebase A–B geçişi. Çoklu seyahat seçimi, yapılandırılmış yönlendirmeler ve güzergâh bağlamı V26-6/V26-6-R kapsamında hâlâ uygulanacak. Kullanıcı fotoğraf V26-2 işini sunucu ekibi dönüşüne kadar beklemeye aldı; sorun kapatılmadı ve canlı istek yapılmadı. Bu turun değişiklikleri yerel; push/yeni AAB/dağıtım yok.


## 28 Kasım — Asistan mesajında fotoğraf önizleme ve büyütme

Kullanıcı canlı fotoğraf yükleme, model yorumlama ve panel kaydının artık çalıştığını bildirdi; bu kullanıcı doğrulamasıdır, bu tur tarafımızdan canlı hesap/model isteği yapılmadı. V26-2 önceki 404 engeli kullanıcı bildirimine göre aşılmıştır; canlı sahiplik/silme/çoklu dosya güvenlik kabulleri ayrıca korunur.

Yeni gönderilen fotoğraflar mesaj kimliğine bağlı oturum belleğinde tutulur. ChatBubble içinde 112dp küçük önizlemeler, birden fazla fotoğrafta yatay kaydırma, dokununca Fit ölçekli tam ekran görüntü ve Fotoğrafı kapat düğmesi eklendi. Sistem geri/dışarı kapatma Dialog yolu ile desteklenir. Coil bellek/disk önbelleği kapalı; ham baytlar mesaj DTO/Room/Firestore içine eklenmedi. Ayrı önizleme bütçesi 16 MB; aşımda en eski mesajın önizlemeleri çıkarılır, mesaj/fotoğraf sayısı korunur. Hesap değişimi, sohbet sıfırlama/geçmiş yükleme ve mevcut fotoğraf temizleme/izin iptali yolu bu önizlemeleri de temizler.

Üretim Kotlin derlemesi ve testDebugUnitTest başarılı: 975 test, 0 hata/başarısızlık. İki yeni JVM testi mesaj eşleştirme, en eski önizlemeyi çıkarma, aynı mesajı değiştirme ve aşırı büyük partiyi tutmama davranışını sınar. Cihazda iki sentetik JPEG ile önizleme/büyütme/kapatma testi ayrıca hazırlanmıştır; sonucu aşağıda kaydedilecek.

Açık kapsam: mevcut oturumdan önce gönderilmiş veya geçmişten yüklenen fotoğrafları göstermek için yetkili attachment okuma/indirme sözleşmesi gerekir. Mevcut mobil sözleşmede yalnız attachment_id var; bu kimlikten serbest URL üretilmedi. Uygulama süreci kapandığında veya önizleme bütçesinden çıktığında görselin tekrar alınması, geçmiş fotoğraf önizlemesi, kalıcı kullanıcı bazlı güvenli saklama/silme ve tam gerçek AiChatScreen uçtan uca kabulü açık. Yeni AAB/push/dağıtım bu tur yapılmadı.


28 Kasım cihaz sonucu: AssistantMessagePhotosDeviceTest SM-T500 Android 12 üzerinde 1/1 geçti (0 hata/atlama). İki sentetik JPEG ile gerçek üretim AssistantMessagePhotos bileşeninde her küçük önizleme tıklanıp büyük görüntünün görünürlüğü ve Fotoğrafı kapat sonrası kaldırılması doğrulandı. Bu bileşen fixture testidir; gerçek hesap/yükleme, tam AiChatScreen, görüntünün piksel düzeyinde görsel kabulü veya geçmişten yükleme testi değildir. Ayrı com.havamania QA uygulama kimliği yerel init script ile kullanıldı; kaynak release applicationId com.havamania.mobile değişmedi. Kullanıcının fotoğrafları okunmadı, sunucu/model isteği yapılmadı. Önceki 975 JVM testi başarılı. Yeni AAB/push yok.


## 28 Kasım — V26-6 ilk seçim adımı: çoklu seyahatten hava sorusu

Asistan başlangıç ekranındaki upcomingPlans.firstOrNull kartı çoklu kayıtta rastgele/örtük tek hedef sunuyordu. Yeni AssistantTripSuggestions sıfır kayıtta kart göstermez, tek kayıtta Havasını sor davranışını korur, çoklu kayıtta kayıt sayısı ve Seyahat seç düğmesini gösterir. Kaydırılabilir pencerede yer/ilçe, tarih aralığı ve varsa çıkış konumu vardır. Seçenek yalnız açık tıklamayla gönderilir; Vazgeç soru göndermez. Seçim durumu owner anahtarıyla tutulur; liste boşalınca pencere kapanır, silinen seçenek listeden çıkar. Gönderim/fotoğraf hazırlama sırasında kontrol devre dışıdır.

AiChatViewModel.askTripWeather güncel activeTravels içinden istenen kimlik ve currentUid ile yeniden çözümler. Yabancı kullanıcı, olmayan/tekrarlı kimlik, demo/arşiv, bitmiş seyahat ve ters tarih aralığı reddedilir; başka seyahate sessiz geçiş yoktur. Soru displayName ile ilçe/il ve tek gün veya tüm tarih aralığını taşır; kapsam dışı günlere kesin tahmin üretmeme uyarısı vardır. Rıza/gönderim yolu mevcut sendMessage üzerinden devam eder. Kayıt notu/koordinat/sağlık verisi eklenmedi.

Bu adım başlangıç kartından açık seçimdir. Serbest yazılan belirsiz seyahat sorusunu otomatik yakalama, konuşma içi seçili kayıt takibi, yapılandırılmış selected_trip_id/platform eylemleri, geçmiş seyahatleri açma ve V26-6-R rota bağlamı henüz uygulanmadı. Gerçek backend/model çoklu seyahat kabulü değildir. Önceki fotoğraf önizleme değişiklikleri korunuyor; geçmiş görsellerin yetkili erişimi açık. Test sonuçları tamamlanınca ayrıca eklenecek. Yeni AAB/push/dağıtım yok.


28 Kasım çoklu seyahat son doğrulama: testDebugUnitTest 979 test, 0 başarısızlık/hata/atlama; yeni AssistantTripQuestionTest 4 test dahil. Üretim Kotlin derlemesi geçti. AssistantTripSuggestionsDeviceTest SM-T500 Android 12 ayrı com.havamania QA paketinde 1/1 geçti: 320dp/yüzde200 yazı, aynı ilçe/şehir farklı tarihli iki kayıtta hiçbir otomatik callback olmaması, ikinci seçeneğin doğru kimliği göndermesi, seçim sırasında silinen kaydın kaldırılması, Vazgeç, tek kayıt kartına dönüş, disabled kontrol, sentetik owner değişimi ve boş listede pencerenin kapanması. Test gerçek üretim seçim bileşeni ve sahte callback kullanır; Firebase A–B girişi, canlı rıza/model veya tam AiChatScreen kabulü değildir. Görsel ekran görüntüsü/TalkBack/yatay/tüm tema kabulü bu testle kapanmaz. Kişisel kullanıcı kayıtları okunmadı, canlı API çağrısı yapılmadı; release applicationId değişmedi. Diff kontrolü geçti. Değişiklikler yerel; push ve yeni AAB yok.


## 28 Kasım — V26-6 belirsizlik ön koşulu: eksik seyahat listesini tam liste gibi aktarmama

Doğrulanan kaynak sorunu: assistantClientContext yalnız ilk 3 kaydın il/tarihini gönderiyor, listenin eksik olduğunu ve ilçe ayrımını belirtmiyordu. Serbest seyahat sorularında platformun ilk kaydı/tarihi varsaymasına veya örnek listeyi tüm seyahatler sanmasına zemin hazırlıyordu. Bu, gerçek modelde yanlış cevap gözlemi olarak değil kaynak bağlamı eksikliği olarak kaydedilir.

AssistantTripContext mevcut 2000 karakterlik trips stringi içinde sürümlü JSON özet üretir. Devam eden/yaklaşan uygun kayıt toplamı, gönderilen/sığmayan sayı, kapsam ve belirsiz soruda yer/tarih seçimi isteme yönlendirmesi var. İlçe/il, kayıt kimliği ve tarih aralığı korunur; demo/arşiv/geçmiş/ters tarih ve yabancı UID dışlanır. ViewModel yakalanmış işlem owner kimliğini context üretimine iletir. Sıfır aktif seyahat açıkça 0 olarak taşınır; geçmiş seyahat yok sonucu çıkarılmaması belirtilir. Kişiselleştirme kapalıysa özet yoktur. Kayıtlar uzun/kaçış karakterli olduğunda bütçe için yalnız tam kayıtlar alınır, JSON ortasından kesilmez. Not/koordinat/UID/sağlık alanı aktarılmaz. Yeni veri okuma veya ağ çağrısı yok; selamlaşma dışı soruların platforma gönderilmesi korunur.

Dış API alanı değişmedi; backend trips stringini aynen taşır. Backend hedefli test_trip_inventory_context.py ve test_platform_v3.py: 43 passed; yeni 2 kişiselleştirme/sözleşme testi dahil. Yeni test dosyası Ruff geçti. Gerçek ağ/model/Firebase çağrısı yapılmadı. Android sonuçları tamamlanınca kaydedilecek. Açık: gerçek platformun belirsiz soruda seçim istemesi; konuşma içi seçili kaydın devamlılığı, kullanıcıya tıklanabilir seçenek dönme ve güvenli uygulama yönlendirmesi. Bu adım bunların tamamı olarak kapatılmaz. Platform kabul notları ASISTAN_PLATFORM_KOPRUSU belgesine eklendi. Önceki fotoğraf önizleme/çoklu seyahat seçim kaynakları korunuyor. Push/yeni AAB/dağıtım yok.


28 Kasım seyahat envanteri son Android doğrulama: üretim Kotlin derlemesi ve testDebugUnitTest geçti; 985 test, 0 başarısızlık/hata/atlama. Yeni AssistantTripContextTest 6 senaryo: sıfır/çok kayıt ve kapsam, 40 kayıtta gönderilen/sığmayan doğru sayısı, ilk üçe sessiz kesmeme, aynı il farklı ilçe/tarih ayrımı ve kararlı sıra, yabancı UID/demo/arşiv/geçmiş/ters tarih/tekrar dışlama, kapalı kişiselleştirme ve özel alanların yokluğu, uzun kaçışlı Unicode içerikte 2000 karakter içinde tam ayrıştırılabilir JSON. Backend hedefli 43 test ve Ruff önceki bu tur koşusunda geçti. Diff whitespace kontrolü geçti. Bu tur cihaz testi veya canlı model çağrısı yapılmadı; UI değiştirilmedi. Önceki çoklu seçim cihaz testi yeni platform davranışı kabulü olarak sayılmaz. Gerçek modelin belirsizlikte açıklama istemesi/eksik envanter ve geçmiş ayrımı için canlı platform kabulü, konuşma içi seçili kayıt ve eylem sözleşmesi açık. Yeni AAB/push/dağıtım yapılmadı.


## 28 Kasım — Eski fotoğraflar: sözleşme bekleme ve önizleme kaybı düzeltmesi

Fotoğraf Eki v4 ve mevcut kaynak yeniden incelendi: platform yükleme/ask alanları var, yetkili eski görsel okuma sözleşmesi yok. Kullanıcı sözleşmeyi ekipten isteyeceğini belirtti. Geçmişten fotoğraf yeniden açma açık/beklemede; varsayımsal platform GET ucu eklenmedi. ASISTAN_PLATFORM_KOPRUSU belgesine ekibe iletilecek gereksinimler eklendi: kesin yol/yanıt, backend kullanıcı eşlemesi/sahiplik, izin/silme/saklama yaşam döngüsü, hata kodları, bayt/piksel/zaman sınırı, log/cache kuralları ve A–B kabul senaryoları. Önerilen mobil proxy yolu yalnız taslaktır, kaynakta mevcut değildir.

Bağımsız kaynak hatası doğrulandı: retainAssistantPreviews bütçeyi aşan tek yeni grubu ekleyip eski kayıtları sırayla çıkarırken en sonunda yeni grubu da çıkarıyor; bütün eski önizlemeler kayboluyordu. Aynı mesajın büyük yeni sürümü de mevcut önizlemesini siliyordu. Yeni iki regresyon düzeltme öncesinde sırasıyla AssertionError ve NoSuchElementException ile başarısız oldu (4 hedefli test/2 başarısızlık); bu beklenen hata kanıtıdır, başarılı test olarak sayılmaz. Önce yeni grubun tek başına bütçeye sığıp sığmadığı kontrol edilir; sığmıyorsa mevcut map korunur. Normal sınır içindeki yeni gruplarda önceki en eski kaydı çıkarma politikası değişmedi. Yeni dosya diske yazılmıyor.

ChatBubble fotoğraf sayısı olduğu halde oturum görseli yoksa Fotoğraf önizlemesi bu oturumda bulunmuyor açıklamasını gösterir; indirme yapılmış gibi boş tıklama/URL oluşturulmaz. Bu metin eski görsele erişimi çözmez; bellekte önizlemesi olmayan yeni/büyük kayıt için de geçerlidir. Tam Android test sonucu aşağıda kaydedilecek. Gerçek kullanıcı fotoğrafı/hesabı veya platform çağrısı kullanılmadı. Yeni AAB/push/dağıtım yok.


28 Kasım önizleme bütçesi son doğrulama: testDebugUnitTest 987 test, 0 başarısızlık/hata/atlama; AssistantPreviewRetentionTest 4/4 geçti. Düzeltme öncesi başarısız olan iki yeni senaryo son koşuda geçti. Üretim Kotlin derlemesi ve diff whitespace kontrolü başarılı. Bu tur cihaz testi veya canlı fotoğraf/API çağrısı yapılmadı; yalnız bütçe davranışı JVM'de doğrulandı, yeni eksik önizleme metni derlendi. Önceki cihaz önizleme kabulü bu yeni koşu gibi sayılmaz. Eski fotoğrafı sunucudan yeniden açma sözleşme bekliyor; yeni AAB/push/dağıtım yok.


## 28 Kasım — V26-6 izin bekleyen/tekrarlanan seyahat sorusunda seçim doğrulaması

Kaynak incelemesinde PendingConsentMessage yalnız üretilmiş soru metnini tutuyordu. Kullanıcı başlangıç kartından seyahat seçtikten sonra izin beklerken kayıt silinmiş/arşivlenmiş veya yer/tarih değiştirilmiş olsa da izin açılınca eski soru yeniden gönderilebiliyordu. Seçim kimliği PendingConsentMessage.tripId ile taşınır; resumeAfterConsent aynı owner/konuşma kontrolünden sonra güncel activeTravels snapshot'ında kimlik ve üretilen yer/tarih sorusunu doğrular. Fark varsa bekleyen soru bırakılır; kullanıcıya kapatılabilir Seyahat bilgisi değişti penceresinde güncel yer/tarihle yeni soru sorması açıklanır. Başka seyahate sessiz geçiş veya yeni soru otomatik üretilmez.

AltikodChatMessage içine geriye uyumlu nullable selectedTripId eklendi. İlk gönderim, sunucunun yeniden izin istemesi ve manuel Tekrar dene yolunda seçim kimliği korunur. Manuel tekrar da aynı güncel kayıt/soru kontrolünden geçer. Eski mesajlarda alan yoksa null okunur; bu eski kayıtlar için geriye dönük seçim kimliği uydurulmaz. Alan yalnız mobil sohbet geçmişi metadatasıdır; yeni chatbot API alanı veya platform eylemi değildir. Hesap değişimi, sohbet sıfırlama ve başka geçmişi yükleme yeni hata durumunu temizler; izin vazgeçme/geri çekme bekleyen gönderimi kaldırmaya devam eder.

Sınır: doğrulama Room akışından en son yayımlanmış activeTravels listesi ve cihaz tarihi üzerindedir; eşzamanlı uzak Firebase işlemi için atomik sunucu garantisi değildir. Tam gerçek ViewModel/Firebase/izin penceresiyle kayıt değiştirip yeniden deneme cihaz kabulü ayrıca açık. Yeni testler üretim geçerlilik politikası ve mesaj JSON/tekrar kimliği uyumluluğunu doğrular; sonuçları tamamlanınca eklenir. Eski fotoğraf okuma sözleşmesi ekipten beklenir. Önceki yerel değişiklikler korunuyor; push/yeni AAB/dağıtım yok.


28 Kasım bekleyen seyahat sorusu son doğrulama: üretim Kotlin derlemesi ve testDebugUnitTest başarılı; 992 test, 0 başarısızlık/hata/atlama. Yeni AssistantPendingTripQuestionTest 5/5: liste sırası/not değişse de aynı seçimin geçmesi, yer/ilçe/başlangıç/bitiş değişikliğinde eski sorunun reddi, silinmiş/arşiv/yabancı kullanıcı/süresi bitmiş kayıtta başka seyahate düşmeme, selectedTripId JSON kalıcılığı ve gerçek assistantMessageForSend tekrar eşleştirmesi, eski alanı olmayan mesajların null ile okunması. Bunlar üretim politika/serileştirme testidir; gerçek ViewModel/Room güncellemesi/Firebase/izin UI uçtan uca testi değildir. Yeni uyarı penceresi derlendi; bu tur cihaz veya canlı model testi yapılmadı. Diff kontrolü geçti. Geçerlilik kaynağı son Room akış snapshot'ıdır; eşzamanlı uzak silme için atomik garanti verilmez. Eski fotoğraf okuma sözleşmesi ve gerçek izin/hesap geçişi kabulü açık. Yeni AAB/push/dağıtım yok.


## 28 Kasım — Bekleyen asistan sorusunda yeni kullanıcı niyetini koruma

Kaynakta iki eksik bulundu: updateDraft yalnız fromDraft=true bekleyen soruyu temizliyordu; seyahat kartından başlayan soru kullanıcı yeni taslak yazsa da kalabiliyordu. Ayrıca yeni kabul edilmiş gönderim/yerel selamlaşma eski bekleyen soruyu her yolda temizlemiyordu. Önceki sorunun gecikmiş izin hatası da kullanıcı yeni taslak yazdıktan sonra yeniden bekleyen soru oluşturabiliyordu.

PendingConsentMessage dağınık slotu AssistantPendingMessages durum nesnesine taşındı. Gerçek taslak değişimi, yeni kabul edilen gönderim, vazgeçme/geri çekme, hesap veya sohbet sıfırlaması önceki niyeti geçersiz kılar. Aynı taslağın yeniden bildirilmesi iptal değildir. Yeni gönderim kabulünden önce busy/soru boyutu/seyahat geçerliliği/yeniden deneme zamanı ve mesaj kimliği doğrulanır; reddedilen giriş eski geçerli soruyu sırf denendi diye değiştirmez. Kabulden sonra alınan intentVersion, sunucudan yeniden rıza gerektiğinde de kontrol edilir; eski sonuç daha yeni soruyu veya taslağı geri yazamaz. take yalnız doğru kullanıcı/konuşma için bir kez döner. Boş slotu kontrol etmek devam eden isteğin sürümünü bozmaz.

Bu düzeltme başlamış model isteğini geri alamaz/iptal etmez; yeni yazılan taslağın eski soru olarak sonradan otomatik gönderilmesini önler. Geçersizleşmiş eski isteğe sunucu yeniden izin isterse izin penceresi yine açılabilir, fakat eski soru sıraya alınmaz ve onaydan sonra otomatik gönderilmez. Fotoğraf, seçili seyahat, tekrar kimliği ve fromDraft metadatası korunur. Bekleyen slot diske yazılmaz. Selamlaşma dışı soruların platforma gitme kuralı değiştirilmedi.

Yeni sekiz test üretim durum nesnesi, sürüm ve yerel selamlaşma yönlendirmesini sınar. Sonuç tamamlanınca eklenecek. Gerçek Firebase/ViewModel/IME/izin ekranı ve gecikmiş HTTP yanıtıyla uçtan uca cihaz kabulü ayrıca açık; bu politika testleri o kabulün yerine geçmez. Eski fotoğraf okuma sözleşmesi ekipten bekleniyor. Önceki yerel kaynaklar korunuyor; push/yeni AAB/dağıtım yok.


28 Kasım bekleyen soru/niyet son doğrulama: üretim Kotlin derlemesi ve testDebugUnitTest başarılı; 1000 test, 0 başarısızlık/hata/atlama. Yeni AssistantPendingMessagesTest 8/8 geçti: kart/yazı alanı kaynaklı soruda taslak değişimi, aynı taslak bildiriminin korunması ve tek tüketim, yeni kabul edilmiş selamlaşmada eski sorunun bırakılmaması (gerçek assistantPromptReply yerel dalıyla), eski hata sonucunun yeni soruyu ezememesi, istekteyken yeni taslak yazma, yanlış owner/konuşmada silme ve geri dönüşte canlanmama, retry/fromDraft/trip metadata korunması, boş slot kontrolünün aktif sürümü bozmaması. Bunlar üretim durum nesnesi ve yönlendirme helper testleridir; gerçek AiChatViewModel/Firebase/IME/izin UI ve gecikmiş HTTP cihaz kabulü değildir. Bu tur canlı servis veya cihaz testi yapılmadı. Diff kontrolü geçti. Eski fotoğraf okuma sözleşmesi, gerçek izin/hesap geçişi ve sohbet içi yapılandırılmış seçim/eylem kabulleri açık. Yeni AAB/push/dağıtım yok.


## 28 Kasım — 1.3.2 / versionCode 8 yayın paketi hazırlığı

Kullanıcı kaynakları GitHub'a göndermeyi ve ardından yeni Play AAB üretmeyi istedi. versionName 1.3.2, versionCode 8 olarak artırıldı (önceki paket 1.3.1/7). Paket com.havamania.mobile, minSdk 24/targetSdk 36 ve release R8 açık kalır. Kaynak son tam Android JVM koşusunda 1000/0 hata/0 atlama; bu koşu sürüm artışından önceki işlev koduna aittir. Bu değişikliklerde backend hedefli 43 test ve Ruff, fotoğraf önizleme ve çoklu seyahat seçimi için önceki izole cihaz senaryoları geçti; gerçek platform/izin/hesap uçtan uca kabulleri ayrıca açıktır.

Paket yeni gönderilen fotoğrafların oturum içi önizleme/büyütmesini, çoklu seyahat seçimini, kapsam/sayı içeren seyahat bağlamını ve bekleyen/tekrarlanan sorularda geçersiz seçim/yeni kullanıcı niyeti kontrollerini içerir. Eski sohbet fotoğraf indirme sözleşmesi bekleniyor; geçmiş görüntülerin yeniden açılması bu sürümle tamamlanmış sayılmaz. Mevcut yükleme anahtarı yerel signing init-script ile kullanılacak; anahtar/şifreler repoya veya teslim dosyasına eklenmeyecek. Son AAB'nin commit/sürüm/sertifika/ZIP/R8/ELF statik kontrolleri build sonrası ayrı teslim kaydında tutulacak. Bu hazırlık kaydı Play kabulü, gerçek 16 KB runtime veya backend dağıtımı anlamına gelmez.


## 30 Kasım — V26-6 seyahat seçim penceresinde geri yükleme ve hesap ayrımı

Yeni StateRestorationTester cihaz senaryosu düzeltme öncesinde SM-T500 Android 12 üzerinde başarısız oldu: A hesabında açık Hangi seyahat? penceresi aynı hesap geri yüklemesinde korundu; kaydedilmiş durum B sahibinin yeni composition'ına verildiğinde pencere açık kaldı. assertDoesNotExist bir Hangi seyahat? düğümü buldu. Bu, açık/kapalı UI tercihinin yanlış hesaba taşınmasıdır; başka hesabın seyahat verisinin okunabildiği veya Firebase yetkisinin aşıldığı saptanmadı. Test sentetik kayıtlar/owner adları kullanır; gerçek Firebase girişi değildir.

AssistantTripSuggestions içindeki yalnız Boolean saklayan rememberSaveable(owner) yerine sahip bilgisini JSON içine alan AssistantTripChooserState eklendi. Aynı owner için açık/kapalı durum korunur; yabancı/boş sahip veya bozuk kayıt kapalı başlar. Saver restore türü Any kabul eder; eski sürümün owner içermeyen Boolean kaydı hataya düşmeden kapalıya döner. UID ayırıcıyla birleştirilmez, JSON kodlanır ve tam eşitlikle karşılaştırılır. Normal canlı hesap değişimi girdi anahtarıyla sıfırlanmaya devam eder; sorunun kaydedilmiş durum geri yükleme tarafı ayrıca korunur. Henüz seçilmemiş seyahat otomatik gönderilmez.

Yeni beş JVM testi aynı/yabancı/boş sahip, eski Boolean, bozuk/yanlış tipte kayıt ve özel karakterli owner ayrımını kapsar. Son koşuda hem tam JVM hem iki AssistantTripSuggestionsDeviceTest senaryosu ayrı com.havamania QA paketinde çalıştırılıyor; sonuç aşağıda eklenecek. Bu yeni değişiklik 28 Kasım'da teslim edilmiş 1.3.2/v8/7458d20 AAB içinde değildir; o dosya değiştirilmedi. Eski fotoğraf okuma sözleşmesi ekipten bekleniyor; Play iç test, gerçek Firebase A–B ve süreç ölümü kabulü açık. Push/yeni AAB/dağıtım yok.


30 Kasım ara doğrulama notu: ilk sahipli-durum düzeltmesi adayı 1005 JVM testinde 1 başarısızlık verdi; yeni malformedMissingOrWrongTypedSavedStateStartsClosed testi yanlış tipli kaydın kabulünü yakaladı. Bu aday tamamlanmış/başarılı sayılmadı ve tablet aşamasına geçilmedi. Son adayda JSON nesnesinin tam owner/choosing alanları, owner'ın metin olması, choosing'in tırnaksız gerçek Boolean olması ayrıca doğrulanır; Kotlin serializer'ın metin biçimindeki Boolean kabulüne güvenilmez. Başarısız ara JVM kaydı .artifacts/chooser-20261130/intermediate altında saklandı. Önceki UI hata kanıtı before-fix altında korunur. Testler son aday için yeniden çalışıyor.


30 Kasım son doğrulama: yerel QA init-script ile com.havamania uygulama kimliğinde ortak üretim Kotlin kodu üzerinde testDebugUnitTest 1005 test/0 başarısızlık/0 hata/0 atlama geçti. Yeni AssistantTripChooserStateTest 5/5 başarılı; yanlış tipli kayıt testi son adayda geçti. Ardından SM-T500 Android 12 üzerinde AssistantTripSuggestionsDeviceTest 2/2 geçti: önceki 320dp/yüzde200 yazı/çoklu kayıt/seçim-silme/disabled/normal owner değişimi senaryosu ve yeni StateRestorationTester aynı sahipte açık tutma/başka sahipte kapalı başlatma senaryosu. B seçim penceresi elle açılınca yalnız B'nin sentetik İzmir kayıtları görüldü; A'nın Balıkesir kayıtları görünmedi; kendiliğinden soru callback'i oluşmadı.

Kaynak release applicationId com.havamania.mobile değişmedi; QA paketi yalnız yerel init-script ile seçildi. Bu test Firebase A–B oturumu veya sunucu veri izolasyonu testi değildir. StateRestorationTester composition save/restore simülasyonudur; gerçek Activity/süreç ölümü, eski uygulama sürümünden Android Bundle yükseltmesi, tüm temalar/TalkBack/yatay kabulü ayrıca açık. Bu tur gerçek kullanıcı hesabı/seyahat verisi/model isteği kullanılmadı. Tablet son derlemede kilitlendi; kullanıcı açtıktan sonra test için şarjda ekran açık kalma ayarı geçici 3 yapıldı ve sonunda önceki 0 değerine geri döndüğü doğrulandı. Son kanıtlar .artifacts/chooser-20261130/after-fix içinde; önceki başarısız sonuçlar silinmedi. Diff whitespace kontrolü geçti.

Bu düzeltme yerel: henüz push veya yeni AAB yok. Teslim edilmiş Havamania-1.3.2-v8-7458d20.aab dosyası değiştirilmedi ve bu yeni düzeltmeyi içermez. Eski sohbet fotoğraf okuma sözleşmesi ekipten bekleniyor; önceki açık yayın/gerçek cihaz/platform kabulleri korunuyor.


## 30 Kasım — Asistan kaydetme penceresinde sahip/sohbet kapsamı ve ortak durum saklama

Kaynak taramasında showEndChatDialog da yalnız rememberSaveable(historyOwner) Boolean girdisine bağlıydı; önceki seyahat seçimi geri yükleme problemine benzer biçim korunuyordu. Bu tur bağımsız eski tam AiChatScreen öncesi/sonrası ölçümü yapılmadı; koruma kaynak incelemesi ve yeni üretim bileşeni testleriyle ele alınıyor. Pencere durumu artık hem historyOwner hem rota conversationId (yeni sohbette ViewModel currentConversationId) ile kapsamlanır. Başka hesap veya sohbetin onayı açılmaz; sahipsiz eski Boolean kapalıya döner.

OwnerSavedFlag ortak yardımcıya çıkarıldı; hesap, mantıksal bayrak kapsamı ve gerçek Boolean tipi birlikte doğrulanır. AssistantTripChooserState uyumluluk yardımcıları owner/choosing JSON biçimini korur; aynı politika kopyalanmaz. Eski beş yardımcı testi ve önceki iki seyahat cihaz senaryosu regresyon için tutulur.

Kaydetme penceresi AssistantChatSavePrompt sunum bileşenine taşındı. İstek yoksa, mesaj yoksa veya geçmiş yükleniyor/hatalıysa (devam eden gerçek save işlemi dışında) gösterilmez. Save işlemi sürerken ilerleme görünür, onay ve vazgeç kilitlenir; yanıt sürerken onay kilitli kalır. Açık Vazgeç düğmesi eklendi; başlık Sohbeti kaydet?, onay Kaydet ve bitir, hata sonrası Tekrar dene biçiminde tutarlı yazıldı. Asıl onay callback'i hâlâ güncel ViewModel mesaj/isSending değerlerini okuyup mevcut owner güvenli HistoryViewModel yolunu kullanır; bu refactor yeni kayıt API'si veya otomatik kaydetme eklemez.

Yeni dört ortak-bayrak JVM testi ve iki üretim kaydetme penceresi cihaz senaryosu eklendi. Aynı sahibe/sohbete restore, farklı sohbet ve sahipte kapatma, otomatik kayıt oluşmaması, Vazgeç ve açık manuel kayıt; boş/yüklenemeyen geçmiş, yanıt sürerken disable, kayıt sürerken disable ve hata sonrası tekrar denenir. Testler ortak üretim helper/sunum bileşenlerini kullanır; tam AiChatScreen/Firebase/Room persistence veya gerçek Android süreç ölümü değildir. Sonuçlar tamamlanınca kaydedilecek. Geçici ekran açık ayarı sonunda geri yüklenecek. Önceki 1.3.2/v8 AAB değişmedi; push/yeni AAB/dağıtım yok. Eski fotoğraf okuma sözleşmesi ekipten bekleniyor.


30 Kasım sohbet kaydetme kapsamı son doğrulama: ayrı com.havamania QA uygulama kimliğinde testDebugUnitTest 1009 test/0 başarısızlık/0 hata/0 atlama geçti. Yeni OwnerSavedFlagTest 4/4 ve önceki AssistantTripChooserStateTest 5/5 başarılı. Üretim Kotlin ve cihaz testi derlemeleri geçti. SM-T500 Android 12 üzerinde 4/4 cihaz senaryosu geçti: AssistantChatSavePromptDeviceTest 2, AssistantTripSuggestionsDeviceTest 2. Kaydetme testleri gerçek üretim helper ve pencere sunumunu kullanır; aynı kapsam restore açık kalır, başka sohbet/owner restore kapalı başlar, otomatik kayıt callback'i yoktur, Vazgeç kayıt yapmaz, açık onay yalnız B:second callback'ini bir kez çağırır. İkinci senaryo boş/yüklenemeyen geçmişte pencere göstermeme, yanıt sürerken onayı engelleme, save sürerken onay/Vazgeç kilidi ve hata sonrası Tekrar dene kontrolünü doğrular. Önceki seyahat seçimi büyük yazı ve restore senaryoları da regresyondan geçti.

Kapsam sınırı: fake kayıt callback'leri ve sentetik owner/konuşma kullanılır; gerçek AiChatScreen ViewModel/Firebase oturumu/Room yazımı/uzak kayıt onayı, gerçek Activity veya süreç ölümü bu koşuda doğrulanmadı. StateRestorationTester composition save/restore kullanıldı. Kaydetme penceresi için tüm tema/büyük yazı/TalkBack matrisi bu testle kapanmaz; önceki seyahat testi yüzde200 senaryosu yalnız kendi bileşenini kapsar. Test gerçek kullanıcı kaydı veya model/API isteği yapmadı. Sonuçlar .artifacts/save-dialog-20261130/results içinde saklandı. Test için geçici 3 yapılan şarjda ekran açık ayarının eski 0 değerine döndüğü doğrulandı. Diff kontrolü başarılı.

Bu tur kaynaklar yerelde; push/yeni AAB/dağıtım yapılmadı. Önceki 1.3.2/v8 AAB değişmedi ve bu yeni kapsam/sunum düzeltmesini içermez. Eski sohbet fotoğraf okuma sözleşmesi ve diğer açık yayın kabulleri korunuyor.


## 30 Kasım — Profil yükleme uyarısında kapatma tercihinin sahibi ve hata kapsamı

ProfileLoadErrorDialog kaynağında dismissed Boolean yalnız rememberSaveable(owner, message) girdileriyle tutuluyordu; önceki kayıtlı UI durumunu geri yükleme problemine benzer biçim burada da vardı. Bu tur eski tam ProfileView/Firebase akışında ayrı bir öncesi ölçümü yapılmadı. Koruma, ortak rememberOwnerFlag ile hem hesaba hem hata kapsamına bağlandı. Aynı sahibin aynı uyarıyı kapatma tercihi korunur; başka sahibi veya farklı hatayı susturmaz. Sahibi olmayan eski Boolean true değeri güvenilir kapatma onayı sayılmaz; false'a dönüp hata görünür kalır.

ProfileLoadErrorScope mesajın UTF-8 SHA-256 özetini kararlı UI kapsamı olarak kullanır. Ham hata metni kayıtlı durum metadatasına kopyalanmaz; bu bir şifreleme/anonimlik garantisi değildir. Kapsam remember(message) ile bir kez hesaplanır. OwnerSavedFlag ortak yorumunda legacy değerlerin false'a döndüğü açıklandı; burada false kapatılmamış uyarı anlamına gelir. Profil okuma/yazma veya sunucu hata kodları değiştirilmedi; Tekrar dene ve Vazgeç callback'leri ayrı kalır.

Yeni dört ProfileLoadErrorScopeTest senaryosu aynı hesap/hata korunması, başka hesap/farklı hata ayrımı, Java String hash çakışması olan iki metnin farklı kapsama gitmesi, ham hata ayrıntısının saved-state metninde olmaması ve sahipsiz eski kapatma kaydı üzerindedir. ProfileLoadErrorUiTest'e StateRestorationTester ile aynı hata/sahip kapalı kalması, B sahibinde görünme, sonra farklı hata mesajında yeniden görünme ve callback sayısı senaryosu eklendi. Önceki LIGHT/DARK yüzde200 yazı ve normal owner değişimi testleri korunur. Sonuçlar tamamlanınca aşağıda eklenecek.

Bunlar gerçek üretim hata penceresi/ortak saver ve sentetik owner/hata callback'leriyle test edilir; tam ProfileViewModel/Firestore/Firebase A–B veya gerçek Activity/süreç ölümü kabulü değildir. Yeni API/model isteği veya gerçek kullanıcı verisi kullanılmıyor. Test için geçici şarjda açık ekran ayarı sonunda geri alınacak. Önceki yerel düzeltmeler ve eski fotoğraf okuma sözleşmesi bekleme maddesi korunuyor; push/yeni AAB/dağıtım yok. Teslim edilmiş 1.3.2/v8 AAB bu yeni değişikliği içermez.


30 Kasım profil uyarısı son doğrulama: ayrı com.havamania QA kimliğinde testDebugUnitTest 1013 test/0 başarısızlık/0 hata/0 atlama geçti; ProfileLoadErrorScopeTest 4/4 başarılı. Üretim Kotlin ve cihaz paketi derlendi. SM-T500 Android 12 üzerinde ProfileLoadErrorUiTest 4/4 geçti: LIGHT/DARK yüzde200 yazıda kapatma/tekrar ayrımı, normal owner değişimi ve yeni StateRestorationTester aynı owner/hata kapalı kalması, B owner'da görünme, farklı hata mesajında yeniden görünme. Yeni restore senaryosunda 1 tekrar ve 3 açık kapatma callback'i beklenen sayıda oluştu; kendiliğinden tekrar yok.

Bunlar üretim pencere/saver ve sentetik owner/mesaj callback testidir; gerçek ProfileViewModel/Firebase/Firestore, gerçek Activity/süreç ölümü veya gecikmiş eski onRetry/onDismiss olayının gerçek modelde beklenen sahibi etkilemesi ayrıca doğrulanmalı. Tam profil akışı/telefon/yatay/TalkBack bu koşuyla kapanmaz; yüzde200 tema kabulü bu bileşenin önceki testleriyle sınırlıdır. Gerçek kullanıcı profili değiştirilmedi; test model/API isteği yapmadı. Şarjda ekran açık ayarı geçici 3'ten eski 0 değerine geri yüklendi ve doğrulandı. Son kanıtlar .artifacts/profile-error-20261130/results altında; diff kontrolü geçti. Kaynaklar yerel, push/yeni AAB/dağıtım yok. Önceki teslim 1.3.2/v8 AAB bu değişikliği içermez; eski fotoğraf okuma sözleşmesi bekleniyor.
