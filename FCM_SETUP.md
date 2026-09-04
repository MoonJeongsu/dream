# 달빛 비결 — FCM 아침 푸시 설정 (AOS)

로컬 `AlarmManager` 알림과 **별개**입니다. Cloud Scheduler + Cloud Functions(A안)로  
매일 **07:30 Asia/Seoul**에 topic `morning_dream` 으로 발송합니다.

## 1. Firebase 콘솔

1. [Firebase Console](https://console.firebase.google.com/)에서 프로젝트 생성 (또는 기존 사용)
2. **Android 앱 추가** — 패키지명: `com.moons.dream`
3. `google-services.json` 다운로드 → `moons-dream/app/google-services.json` 에 배치  
   (`google-services.json.example` 참고)
4. Cloud Messaging API(V1) 사용 가능 상태인지 확인
5. 요금제 **Blaze**(종량제) — Scheduler 함수 배포에 필요

## 2. 프로젝트 ID 연결

루트 `.firebaserc` 의 `default` 를 실제 프로젝트 ID로 바꿉니다.

```bash
firebase use YOUR_PROJECT_ID
```

## 3. Functions 배포

```bash
cd c:\projects\dream\functions
npm install
cd ..
firebase deploy --only functions
```

배포 후 Functions 목록에 `sendMorningDreamPush` (asia-northeast3, cron `30 7 * * *`) 가 보여야 합니다.

## 4. 앱 빌드

`moons-dream/app/google-services.json` 이 있어야 `assembleDebug` / Release 가 됩니다.

## 5. 푸시가 안 올 때 체크리스트 (다른 프로젝트에서 자주 깨짐)

| 항목 | 기대값 |
|------|--------|
| Topic 구독 | 앱이 `morning_dream` 구독 (Application/MainActivity + onNewToken) |
| channelId | Functions `fcm_morning_dream` = Manifest meta-data = 앱에서 생성한 채널 |
| 알림 권한 | Android 13+ `POST_NOTIFICATIONS` 허용 |
| google-services.json | 패키지 `com.moons.dream` 과 동일 프로젝트 |
| Blaze + Scheduler | 함수가 실제로 07:30에 실행되는지 Functions 로그 확인 |
| 로컬 알림과 혼동 | 로컬 채널은 `dream_morning`, FCM 은 `fcm_morning_dream` |
| 딥링크 | data `open_dream` = `"true"` (문자열). MainActivity가 boolean+string 모두 처리 |

수동 테스트 (콘솔 또는 CLI):

```bash
# 예: Admin SDK / curl 로 topic 에 테스트 메시지 발송 후
# Logcat: DreamFcmService / FcmTopicManager
```

## 상수 요약

- Topic: `morning_dream`
- Channel: `fcm_morning_dream`
- Extra: `open_dream` = `"true"` → 꿈해몽 탭
