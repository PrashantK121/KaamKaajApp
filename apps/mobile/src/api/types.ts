// Mirrors docs/api/openapi.yaml — keep in sync (or generate later with openapi-typescript).
export type LoginChallenge = { challengeId: string; code: string; waLink: string; expiresAt: string };
export type ChallengeStatus = { status: 'PENDING' | 'VERIFIED' | 'EXPIRED'; accessToken?: string };

export type Category = { id: string; nameEn: string; nameHi: string; iconKey: string };

export type ProviderSummary = {
  id: string;
  name: string;
  categories: string[];
  distanceKm: number;
  availableNow: boolean;
  recentlyActive: boolean;
  ratingAvg: number;
  ratingCount: number;
  startingPriceInr?: number;
  phone: string;
};
