import * as Linking from 'expo-linking';
import { coreApi, saveToken } from '@/api/client';
import type { ChallengeStatus, LoginChallenge } from '@/api/types';

/**
 * Reverse-OTP login (docs/WHATSAPP_LOGIN.md):
 * 1. create challenge  2. open WhatsApp with prefilled code  3. poll until VERIFIED.
 */
export async function loginWithWhatsApp(role: 'consumer' | 'provider', pollMs = 2000, timeoutMs = 300_000) {
  const challenge = await coreApi<LoginChallenge>('/v1/auth/whatsapp/challenge', {
    method: 'POST',
    body: JSON.stringify({ role }),
  });
  await Linking.openURL(challenge.waLink);

  const deadline = Date.now() + timeoutMs;
  while (Date.now() < deadline) {
    const s = await coreApi<ChallengeStatus>(`/v1/auth/whatsapp/challenge/${challenge.challengeId}`);
    if (s.status === 'VERIFIED' && s.accessToken) {
      await saveToken(s.accessToken);
      return true;
    }
    if (s.status === 'EXPIRED') return false;
    await new Promise((r) => setTimeout(r, pollMs));
  }
  return false;
}
