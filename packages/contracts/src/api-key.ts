export type ApiKeyEnvironment = "TEST" | "LIVE";

export interface ApiKeyRecord {
  id: string;
  name: string;
  keyId: string;
  environment: ApiKeyEnvironment;
  isActive: boolean;
  createdAt: string;
  expiresAt: string | null;
  lastUsedAt: string | null;
  permissions: string[];
  rateLimit: number;
  rateLimitMax: number;
  requestsThisMonth: number;
}

export interface CreateApiKeyPayload {
  name: string;
  environment: ApiKeyEnvironment;
  expiresInDays?: number;
  permissions?: string[];
}

export interface CreateApiKeyResponse extends ApiKeyRecord {
  fullKey: string;
}

export interface RegenerateApiKeyResponse {
  newKey: {
    fullKey: string;
  };
}

export interface ApiKeyUsageLog {
  id: string;
  keyId: string;
  apiKeyId: string;
  businessId: string;
  method: string;
  path: string;
  statusCode: number;
  responseTimeMs: number;
  ip?: string | null;
  userAgent?: string | null;
  createdAt: string;
}

export interface ApiKeyUsageLogsResponse {
  keyId: string;
  keyName: string;
  page: number;
  limit: number;
  total: number;
  totalPages: number;
  requestsThisMonth: number;
  successRateThisMonth: number;
  logs: ApiKeyUsageLog[];
}

export interface ApiKeyUsageStats {
  totalKeys: number;
  activeKeys: number;
  expiredKeys: number;
  recentUsage: Array<{
    name: string;
    keyId: string;
    lastUsed: string;
    environment: ApiKeyEnvironment;
  }>;
}

export interface ApiKeyRateLimitStatus {
  limit: number;
  remaining: number;
  resetTime: number;
  resetTimeFormatted: string;
  windowSizeMinutes: number;
}
