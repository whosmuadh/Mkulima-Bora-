const functions = require("firebase-functions");
const { GoogleGenerativeAI } = require("@google/generative-ai");

// Stage 3: Store the API key securely.
const genAI = new GoogleGenerativeAI(process.env.GEMINI_API_KEY);

/**
 * AI Weather & Farming Advisor.
 * Uses Gemini to fetch weather (via internal tools) and provide farming advice.
 */
exports.getWeatherAdvice = functions.https.onCall(async (data, context) => {
    if (!context.auth) {
        throw new functions.https.HttpsError('unauthenticated', 'Must be logged in.');
    }

    const model = genAI.getGenerativeModel({
        model: "gemini-1.5-flash",
        // We prompt the model to act as a weather station + agronomist
    });

    const location = data.location || "Nairobi, Kenya";
    const prompt = `
        Get the current weather and 5-day forecast for ${location}.
        Then, for EACH day, provide:
        1. Temperature and condition (e.g. Sunny, Heavy Rain).
        2. A "Farmer's Action": What should a farmer do that day? (e.g. "Good for spraying", "Avoid weeding - rain expected", "Apply mulch").

        Format the response as a clear list.
    `;

    try {
        const result = await model.generateContent(prompt);
        const response = await result.response;
        return { text: response.text() };
    } catch (error) {
        console.error("Weather AI Error:", error);
        throw new functions.https.HttpsError('internal', 'Weather fetch failed.');
    }
});

exports.getMkulimaAdvice = functions.https.onCall(async (data, context) => {
    if (!context.auth) throw new functions.https.HttpsError('unauthenticated', 'Must be logged in.');
    const model = genAI.getGenerativeModel({ model: "gemini-1.5-flash" });
    try {
        const result = await model.generateContent(data.prompt);
        const response = await result.response;
        return { text: response.text() };
    } catch (error) {
        throw new functions.https.HttpsError('internal', 'Advice generation failed.');
    }
});

exports.analysePlantImage = functions.https.onCall(async (data, context) => {
    if (!context.auth) throw new functions.https.HttpsError('unauthenticated', 'Must be logged in.');
    const model = genAI.getGenerativeModel({ model: "gemini-1.5-flash" });
    try {
        const imagePart = { inlineData: { data: data.imageBase64, mimeType: "image/jpeg" } };
        const prompt = "ACT AS AN EXPERT PLANT PATHOLOGIST. Identify crop, diagnose disease/pest, and provide treatment plan for a Kenyan farmer.";
        const result = await model.generateContent([prompt, imagePart]);
        const response = await result.response;
        return { text: response.text() };
    } catch (error) {
        throw new functions.https.HttpsError('internal', 'Image analysis failed.');
    }
});
