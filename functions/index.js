/**
 * 매일 07:30 Asia/Seoul — topic `morning_dream` 로 FCM 푸시 (AOS).
 * 문구 6종을 KST day-of-year 로 선택 (스케줄 재시도에도 같은 날 동일 문구).
 *
 * 배포: 프로젝트 루트에서 `firebase deploy --only functions` (Blaze 플랜 필요)
 */
const { initializeApp, getApps } = require("firebase-admin/app");
const { getMessaging } = require("firebase-admin/messaging");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const { logger } = require("firebase-functions");
const { setGlobalOptions } = require("firebase-functions/v2");

setGlobalOptions({ region: "asia-northeast3" });

/** 배포 분석(discovery) 타임아웃 방지 — Admin 초기화는 핸들러에서 */
function ensureAdmin() {
  if (getApps().length === 0) {
    initializeApp();
  }
}

/** 앱 FcmConstants.DAILY_TOPIC 과 동일해야 함 */
const DAILY_TOPIC = "morning_dream";
/** 앱 FcmConstants.CHANNEL_ID / Manifest default_notification_channel_id 와 동일해야 함 */
const CHANNEL_ID = "fcm_morning_dream";

const MESSAGES = [
  {
    title: "💭 아차! 어젯밤 그 꿈, 잊어버리기 전에!",
    body: "아침이 되면 금방 흐릿해지는 꿈의 기억. 지금 바로 어떤 의미인지 무료로 확인해보세요.",
  },
  {
    title: "지금이 꿈을 가장 잘 기억하는 시간 ⏰",
    body: "간밤에 꾼 꿈, 혹시 길몽은 아닐까요? 기억이 날아가기 전에 서둘러 해몽해보세요!",
  },
  {
    title: "생생했던 어젯밤 꿈, 무슨 뜻일까요?",
    body: "1분만 지나도 까먹는 꿈! 눈뜬 직후인 지금 바로 해몽해 드립니다.",
  },
  {
    title: "🌟 좋은 아침입니다! 대박의 징조가 있나요?",
    body: "왠지 모르게 기분 좋은 꿈을 꾸셨다면 행운이 찾아올 길몽일지도 몰라요. 지금 바로 확인해보세요!",
  },
  {
    title: "오늘의 행운은 어젯밤 꿈속에! 🍀",
    body: "꿈이 당신에게 전하는 특별한 행운의 메시지를 해몽으로 풀어보며 기분 좋게 하루를 시작하세요.",
  },
  {
    title: "커피 한 잔과 함께하는 아침 꿈 풀이 ☕",
    body: "출근길, 등굣길에 가볍게 읽어보는 나의 꿈 이야기. 오늘 하루를 미리 점쳐보세요.",
  },
];

/** Asia/Seoul 기준 연중 일수(1–366) */
function kstDayOfYear(date = new Date()) {
  const parts = new Intl.DateTimeFormat("en-US", {
    timeZone: "Asia/Seoul",
    year: "numeric",
    month: "numeric",
    day: "numeric",
  }).formatToParts(date);
  const get = (type) => Number(parts.find((p) => p.type === type).value);
  const year = get("year");
  const month = get("month");
  const day = get("day");
  const start = Date.UTC(year, 0, 0);
  const current = Date.UTC(year, month - 1, day);
  return Math.floor((current - start) / 86_400_000);
}

/**
 * 날짜별 로테이션(=일별 랜덤 체감).
 * Math.random() 은 Scheduler retry 시 다른 문구가 두 번 나갈 수 있어 사용하지 않음.
 */
function pickDailyMessage(date = new Date()) {
  const day = kstDayOfYear(date);
  const index = ((day - 1) * 7 + 3) % MESSAGES.length;
  return {
    ...MESSAGES[index],
    rotationIndex: index,
  };
}

exports.sendMorningDreamPush = onSchedule(
  {
    schedule: "30 7 * * *",
    timeZone: "Asia/Seoul",
    retryCount: 2,
  },
  async () => {
    ensureAdmin();
    const { title, body, rotationIndex } = pickDailyMessage();
    const messageId = await getMessaging().send({
      topic: DAILY_TOPIC,
      notification: { title, body },
      data: {
        open_dream: "true",
        rotation_index: String(rotationIndex),
      },
      android: {
        priority: "high",
        notification: {
          channelId: CHANNEL_ID,
          defaultSound: true,
        },
      },
    });
    logger.info("Morning dream push sent", {
      messageId,
      topic: DAILY_TOPIC,
      channelId: CHANNEL_ID,
      rotationIndex,
      title,
      body,
    });
  },
);
