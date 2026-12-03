const functions = require('firebase-functions');
const admin = require('firebase-admin');
admin.initializeApp();

/**
 * Triggered when a new Notice is added to the Realtime Database.
 * Path: /Notice/{noticeId}
 * This automatically sends a notification to the 'announcements' topic.
 */
exports.sendNoticeNotification = functions.database.ref('/Notice/{noticeId}')
    .onCreate((snapshot, context) => {
        const notice = snapshot.val();
        
        // Validate data
        if (!notice || !notice.title || !notice.description) {
            console.log('Invalid notice data');
            return null;
        }

        const title = notice.title;
        const body = notice.description;
        const imageUrl = notice.imageUrl || "";

        // Construct the notification payload
        const message = {
            notification: {
                title: title,
                body: body
            },
            android: {
                notification: {
                    channel_id: "announcements"
                }
            },
            data: {
                title: title,
                body: body,
                type: "notice",
                imageUrl: imageUrl,
                click_action: "FLUTTER_NOTIFICATION_CLICK"
            },
            topic: "announcements"
        };

        // Send the message
        return admin.messaging().send(message)
            .then((response) => {
                console.log('Successfully sent message:', response);
                return null;
            })
            .catch((error) => {
                console.log('Error sending message:', error);
                return null;
            });
    });

/**
 * HTTP API to Subscribe a token to a topic.
 * Usage: POST /subscribeToTopic
 * Body: { "token": "DEVICE_TOKEN", "topic": "TOPIC_NAME" }
 */
exports.subscribeToTopic = functions.https.onRequest(async (req, res) => {
    const token = req.body.token;
    const topic = req.body.topic;

    if (!token || !topic) {
        res.status(400).send('Missing token or topic');
        return;
    }

    try {
        await admin.messaging().subscribeToTopic(token, topic);
        res.status(200).send(`Successfully subscribed to ${topic}`);
    } catch (error) {
        console.error('Error subscribing to topic:', error);
        res.status(500).send('Error subscribing to topic');
    }
});
