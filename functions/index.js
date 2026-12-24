const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { randomInt } = require("node:crypto");

initializeApp();

const db = getFirestore();
const CODE_PREFIX = "R";
const CODE_LENGTH = 6;
const ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
const MAX_COLLISION_RETRIES = 8;

/**
 * Creates or returns the authenticated user's permanent Parents Care code.
 *
 * Code ownership is reserved in a Firestore transaction. The uniqueCodes
 * document ID is the code itself, so concurrent attempts cannot claim it
 * for two different accounts.
 */
exports.generateUniqueCode = onCall(
  {
    region: "asia-south1",
    maxInstances: 10,
    // Enable App Check enforcement after the Android App Check provider is
    // configured in the app and registered in Firebase.
    enforceAppCheck: false,
  },
  async (request) => {
    const uid = request.auth?.uid;
    if (!uid) {
      throw new HttpsError("unauthenticated", "Sign in before generating a code.");
    }

    const ownerCodeRef = db.collection("users").doc(uid)
      .collection("private").doc("uniqueCode");

    for (let attempt = 0; attempt < MAX_COLLISION_RETRIES; attempt += 1) {
      const candidate = CODE_PREFIX + Array.from(
        { length: CODE_LENGTH },
        () => ALPHABET[randomInt(ALPHABET.length)]
      ).join("");

      const candidateRef = db.collection("uniqueCodes").doc(candidate);

      const result = await db.runTransaction(async (transaction) => {
        const ownerSnapshot = await transaction.get(ownerCodeRef);

        if (ownerSnapshot.exists) {
          const existingCode = ownerSnapshot.get("code");
          if (typeof existingCode !== "string" ||
              !/^R[A-Z0-9]{6}$/.test(existingCode)) {
            throw new HttpsError("data-loss", "The saved code record is invalid.");
          }

          const existingCodeRef = db.collection("uniqueCodes").doc(existingCode);
          const existingCodeSnapshot = await transaction.get(existingCodeRef);

          if (!existingCodeSnapshot.exists ||
              existingCodeSnapshot.get("uid") !== uid ||
              existingCodeSnapshot.get("active") !== true) {
            throw new HttpsError("data-loss", "The saved code ownership record is inconsistent.");
          }

          return { code: existingCode, created: false };
        }

        const codeSnapshot = await transaction.get(candidateRef);
        if (codeSnapshot.exists) {
          return { collision: true };
        }

        transaction.create(candidateRef, {
          uid,
          active: true,
          createdAt: FieldValue.serverTimestamp(),
        });

        transaction.create(ownerCodeRef, {
          code: candidate,
          createdAt: FieldValue.serverTimestamp(),
        });

        return { code: candidate, created: true };
      });

      if (!result.collision) {
        return { code: result.code, created: result.created };
      }
    }

    throw new HttpsError(
      "resource-exhausted",
      "Could not reserve a unique code. Please try again."
    );
  }
);
