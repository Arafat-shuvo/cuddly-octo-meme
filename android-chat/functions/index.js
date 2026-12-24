const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");

initializeApp();

exports.notifyRoomMembers = onDocumentCreated(
  "rooms/{roomId}/messages/{messageId}",
  async (event) => {
    const message = event.data?.data();
    if (!message || !message.text || !message.senderId) return;

    const db = getFirestore();
    const users = await db.collection("users").get();
    const tokens = users.docs
      .filter((doc) => doc.id !== message.senderId)
      .map((doc) => doc.get("fcmToken"))
      .filter((token) => typeof token === "string" && token.length > 0);

    if (tokens.length === 0) return;

    const response = await getMessaging().sendEachForMulticast({
      tokens,
      notification: {
        title: message.senderName || "New message",
        body: String(message.text).slice(0, 180),
      },
      data: {
        roomId: event.params.roomId,
        messageId: event.params.messageId,
      },
      android: { priority: "high" },
    });

    const staleTokens = [];
    response.responses.forEach((result, index) => {
      if (!result.success &&
          ["messaging/registration-token-not-registered",
           "messaging/invalid-registration-token"].includes(result.error?.code)) {
        staleTokens.push(tokens[index]);
      }
    });

    if (staleTokens.length) {
      const stale = await db.collection("users")
        .where("fcmToken", "in", staleTokens.slice(0, 30)).get();
      const batch = db.batch();
      stale.docs.forEach((doc) => batch.update(doc.ref, { fcmToken: null }));
      await batch.commit();
    }
  }
);
