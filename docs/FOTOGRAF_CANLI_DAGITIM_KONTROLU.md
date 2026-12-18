# Fotoğraf yükleme — canlı dağıtım kontrolü

27 Kasım 2026. Öncelik 1 / V26-2. Yerel kod testleri başarılı; canlı fotoğraf kabulü henüz açık.

## Doğrulanan bulgu

https://api.havamania.com üzerinde kimliksiz ve dosyasız kontroller:

| İstek | Canlı sonuç | Güncel kaynakta beklenen |
| --- | --- | --- |
| GET /health | 200 | 200 |
| GET /v1/chatbot/consent | 401 | 401 |
| POST /v1/chatbot/attachments | 404 (Not Found) | 401 |

Önce çalışan backend imajı/kodu ve reverse proxy yolu kontrol edilmeli. Yerel Docker Desktop'ı başlatmak uzak API'yi güncellemez. Bu bulgu platform /api/bridge/upload ucunun veya köprü anahtarının ayrıca hazır olduğunu kanıtlamaz.

## Sunucu ekibinin uygulayacağı kontrol

Komutlar backend Python ortamında çalışır. Bunlar dağıtım komutu değildir; veri silmez, dosya/token/anahtar/soru göndermez.

```sh
python -m app.photo_deployment_check --base-url https://api.havamania.com
```

Beklenen çıkış kodu 0 ve routing_ok=true. Mevcut 404 durumunda 1 döner. Redirect otomatik izlenmez. Bu modül sunucuda bulunmuyorsa kontrol modülünü içeren sürüm henüz kurulmamıştır; yalnız bu durumdan fotoğraf yolunun bulunmadığı sonucu çıkarılmaz.

Konteynerdeki servisle dış adresi ayırmak için aynı güncel backend ortamında:

```sh
python -m app.photo_deployment_check --base-url http://127.0.0.1:8000
```

İç kontrol 401, dış kontrol 404 ise proxy/gateway yolu incelenir. İkisi de fotoğraf için 404 ise çalışan uygulamada route/sürüm/prefix kontrol edilir. /v1/chatbot/attachments route'u güncel kaynakta app/api/v1/routes/chatbot.py içinde; app/api/v1/router.py üzerinden kayıtlıdır. Üretim Dockerfile backend/pyproject.toml ile kurar; python-multipart ve httpx çalışma zamanı bağımlılıkları bulunmalı.

## Dağıtım ve son kabul

Sunucu yöneticisi çalışan servis adı, mevcut imaj/commit, compose dosyası ve proxy yapılandırmasını belirlemeli. Bu bilgiler doğrulanmadan rastgele compose up, migration, veritabanı silme veya servis değiştirme komutu uygulanmamalı. Dağıtım mevcut sunucunun yöntemiyle yapılır; bu belge sunucuya erişim sağlamaz.

Routing kontrolünün geçmesi yükleme kabulü değildir. Sonrasında izin verilen hesapta güncel rıza ile gerçek JPEG/PNG yüklemesi 201, dönen attachment_id ile ask 200 ve model/panelde görüntü kanıtı gerekir. Tekrar deneme aynı request_id/fotoğraf kimliklerini korumalı. Mevcut hesapla test kullanıcı tarafından onaylandı; henüz fotoğraf/model isteği gönderilmedi.

Platform kaynaklı güvenli tanılar: 503 bridge_auth_failed (platform 401/403), 503 upload_endpoint_unavailable (platform 404/405/501), 503 not_configured (yayın/bağlantı hazır değil). Gerçek mobil/backend 401 ise oturum doğrulaması ayrıdır. Ham hata metni veya anahtar paylaşılmaz.

## 4 Aralık — sohbete bağlanmamış yüklemeler ve bağlantı kesilmesi

Platform ekibinin kullanıcı tarafından iletilen Fotoğraf Eki sürüm 5 sözleşmesi, 24 saat içinde hiçbir soruya bağlanmayan yüklemelerin otomatik silineceğini belirtir. Mobil backend dosyayı kalıcı saklamaz; sınırlı gövdeyi bellekte okuyup köprüye iletir. Temizleme görevi ve platform dosya deposu bu depoda bulunmaz. Bu sözleşme bilgisi, canlı temizleme görevinin çalıştığının kanıtı değildir.

Backend artık gövde okunurken ClientDisconnect durumunu güvenli 499 client_disconnected yanıtına çevirir. Gövde tamamlanınca ve platform çağrısından hemen önce bağlantı tekrar kontrol edilir; kopuk bağlantı saptanırsa platforma yükleme yapılmaz ve kapasite serbest bırakılır. İşlem için güncel backend dağıtımı gerekir. Son kontrolün ardından başlayan uzak yükleme, istemci bağlantısı sonradan koptu diye geri alınmış sayılmaz.

Platform tarafında izole test hesabıyla doğrulanacak kabul:

- Bir fotoğraf yüklenip hiçbir ask isteğine bağlanmaz; yalnız test kullanıcısı ve attachment_id ile yaşam döngüsü takip edilir. TTL başlangıcı, temizleme işinin çalışma aralığı ve en geç silme zamanı platform ekibince netleştirilir.
- Sözleşmedeki 24 saat sınırı için tercihen kontrollü saat kullanan platform testi çalıştırılır. Süre dolunca photo ucu not_found vermeli; hem dosya deposu hem ilişkisiz metadata kaydı temizlenmiş olmalıdır. İşin yeniden başlama ve başarısız çalışmayı tekrar deneme davranışı da kanıtlanır.
- Aynı testte soruya bağlanmış kontrol fotoğrafı ve başka kullanıcının fotoğrafı korunur. Bağlı dosyalara yetim temizliği uygulanmamalıdır.
- Mobil/backend zaman aşımında otomatik upload tekrarı yapılmadığı ve belirsiz kabul edilmiş dosyanın aynı TTL sürecine girdiği kontrol edilir. Mevcut sözleşmede ayrı tek-fotoğraf iptal/silme veya upload idempotency ucu tanımlı değildir; böyle bir uç eklenmeden yol/yanıt biçimi tahmin edilmez.

Canlı kanıt henüz alınmadı. Test kanıtında iş zamanı, sonuç kodu ve test kimlikleri yeterlidir; köprü anahtarı, Firebase tokenı veya kullanıcı fotoğrafı paylaşılmaz.
