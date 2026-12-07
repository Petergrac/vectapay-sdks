/**
 * Support-ticket and email-delivery contracts shared by the backend, web app, and admin console.
 * String values are persisted in the database and returned by the API — changing one is a
 * breaking schema and API change.
 */

export enum SupportTicketCategory {
  GENERAL = "general",
  MERCHANT_SUPPORT = "merchant_support",
  PAYMENT_ISSUE = "payment_issue",
  DISPUTE = "dispute",
  PARTNERSHIP = "partnership",
  SECURITY = "security",
  COMPLIANCE = "compliance",
}

export enum SupportTicketStatus {
  NEW = "new",
  OPEN = "open",
  AWAITING_CUSTOMER = "awaiting_customer",
  RESOLVED = "resolved",
  SPAM = "spam",
}

export enum SupportTicketPriority {
  LOW = "low",
  NORMAL = "normal",
  HIGH = "high",
  URGENT = "urgent",
}

export enum SupportTicketEventType {
  CREATED = "created",
  STATUS_CHANGED = "status_changed",
  REPLY_SENT = "reply_sent",
  NOTE_ADDED = "note_added",
  EMAIL_BOUNCED = "email_bounced",
  EMAIL_COMPLAINED = "email_complained",
}

export enum SupportTicketEventActorType {
  SYSTEM = "system",
  ADMIN = "admin",
  CUSTOMER = "customer",
}

export enum EmailOutboxStatus {
  PENDING = "pending",
  SENDING = "sending",
  SENT = "sent",
  FAILED = "failed",
  DEAD = "dead",
  SUPPRESSED = "suppressed",
}

export enum EmailSuppressionReason {
  HARD_BOUNCE = "hard_bounce",
  COMPLAINT = "complaint",
  UNSUBSCRIBED = "unsubscribed",
  MANUAL = "manual",
}

export interface CreateSupportTicketRequest {
  name: string;
  email: string;
  phone?: string | null;
  category: SupportTicketCategory;
  subject: string;
  message: string;
  consentToContact: boolean;
  /** Signed timestamp token issued by the support API. */
  timestampToken: string;
  /** Cloudflare Turnstile token, when Turnstile is enabled. */
  turnstileToken?: string;
  /** Hidden honeypot field. Real users leave it empty. */
  companyWebsite?: string;
}

export interface CreateSupportTicketResponse {
  reference: string;
}

export interface SupportContactTokenResponse {
  /** Opaque HMAC token proving when the visitor opened the contact form. */
  token: string;
  expiresInSeconds: number;
}

/** Admin console response shapes. The console is internal, so these expose the ticket's
 *  operational fields but never the IP hash or user-agent. */
export interface SupportTicketSummaryDto {
  id: string;
  reference: string;
  name: string;
  email: string;
  category: SupportTicketCategory;
  subject: string;
  status: SupportTicketStatus;
  priority: SupportTicketPriority;
  createdAt: string;
  firstResponseAt: string | null;
  resolvedAt: string | null;
}

export interface SupportTicketEventDto {
  id: string;
  type: SupportTicketEventType;
  actorType: SupportTicketEventActorType;
  actorId: string | null;
  metadata: Record<string, unknown>;
  createdAt: string;
}

export interface SupportTicketDetailDto extends SupportTicketSummaryDto {
  phone: string | null;
  message: string;
  userId: string | null;
  businessId: string | null;
  spamScore: number | null;
  consentToContact: boolean;
  updatedAt: string;
  allowedStatuses: SupportTicketStatus[];
  events: SupportTicketEventDto[];
}

export interface SupportTicketPageDto {
  items: SupportTicketSummaryDto[];
  total: number;
  page: number;
  limit: number;
}

export interface UpdateSupportTicketRequest {
  status?: SupportTicketStatus;
  priority?: SupportTicketPriority;
}

export interface SupportTicketNoteRequest {
  body: string;
}

export interface SupportTicketReplyRequest {
  body: string;
  agentName?: string | null;
}
