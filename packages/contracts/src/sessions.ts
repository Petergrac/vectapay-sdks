export type AuthSessionType = "session" | "trusted_device";

/**
 * Single-use credential for the Socket.IO handshake. The browser socket connects
 * directly to the API origin, so it cannot carry the Vercel-hosted session cookie;
 * this ticket is minted over the cookie-authenticated REST path instead.
 */
export interface WsTicketResponse {
  ticket: string;
}

export interface AuthSessionSummary {
  id: string;
  type: AuthSessionType;
  ipAddress: string | null;
  userAgent: string | null;
  createdAt: string;
  lastUsedAt: string | null;
  expiresAt: string;
  isCurrent: boolean;
}
