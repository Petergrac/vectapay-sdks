export type BusinessMembershipRole =
  | "OWNER"
  | "ADMIN"
  | "DEVELOPER"
  | "FINANCE"
  | "SUPPORT";

export type BusinessMembershipStatus = "INVITED" | "ACTIVE" | "SUSPENDED";

export type BusinessInvitationStatus =
  | "PENDING"
  | "ACCEPTED"
  | "REVOKED"
  | "EXPIRED";

export type BusinessStatus = "ACTIVE" | "RESTRICTED" | "SUSPENDED" | "CLOSED";

export interface WorkspaceCapabilities {
  canManagePaymentMethods: boolean;
  canViewBilling: boolean;
  canUseDeveloperTools: boolean;
  canManagePayouts: boolean;
  canManagePaymentLinks: boolean;
  canManagePayments: boolean;
  canExportReports: boolean;
  canManageTeam: boolean;
  canManageCustomers: boolean;
  canManageSubscriptions: boolean;
  canManageBilling: boolean;
  canManagePayoutPolicy: boolean;
}

export interface BusinessWorkspaceSummary extends WorkspaceCapabilities {
  id: string;
  name: string;
  phoneNumber?: string | null;
  logoUrl?: string | null;
  subscriptionTier: string;
  role: BusinessMembershipRole;
  isDefault: boolean;
  developerModeEnabled: boolean;
  status: BusinessStatus;
  canSignIn: boolean;
  canCollect: boolean;
  canPayout: boolean;
  canUseApi: boolean;
  statusReason: string | null;
}

export interface WorkspaceRoleAccessEntry {
  role: BusinessMembershipRole;
  capabilities: WorkspaceCapabilities;
}

export interface WorkspaceRoleAccess {
  roles: WorkspaceRoleAccessEntry[];
}

export interface BusinessWorkspaceProvisioning {
  ownedBusinessCount: number;
  maxOwnedBusinesses: number | null;
  remainingOwnedBusinesses: number | null;
  canProvisionOwnedBusinesses: boolean;
  sponsorBusinessId: string | null;
  sponsorBusinessName: string | null;
}

export interface BusinessContext {
  activeBusiness: BusinessWorkspaceSummary | null;
  businesses: BusinessWorkspaceSummary[];
  workspaceProvisioning: BusinessWorkspaceProvisioning;
}

export type BusinessFeatureCapability =
  | "analytics"
  | "reportingManual"
  | "reportingAutomation"
  | "payouts"
  | "reconciliation"
  | "multiBusiness"
  | "customBranding"
  | "customDomain";

export interface BusinessFeatureEntitlements {
  analytics: boolean;
  reportingManual: boolean;
  reportingAutomation: boolean;
  payouts: boolean;
  reconciliation: boolean;
  multiBusiness: boolean;
  customBranding: boolean;
  customDomain: boolean;
}

export interface BusinessEntitlements {
  businessId: string;
  tier: string;
  planCode: string;
  subscriptionStatus: string;
  paymentLimit: number | null;
  customBrandingEnabled: boolean;
  customDomainEnabled: boolean;
  supportLevel: string;
  featureFlags: Record<string, unknown> | null;
  capabilities: BusinessFeatureEntitlements;
}

export interface CreateBusinessInput {
  name: string;
  phoneNumber?: string;
  developerModeEnabled?: boolean;
}

export interface BusinessProfile {
  id: string;
  name: string;
  phoneNumber: string | null;
  supportEmail: string | null;
  receiptFooter: string | null;
  logoUrl: string | null;
  customerPortalSlug: string | null;
  subscriptionTier: string;
  role: BusinessMembershipRole;
  isDefault: boolean;
  developerModeEnabled: boolean;
  developerModeEnabledAt: string | null;
}

export interface UpdateBusinessProfileInput {
  name?: string;
  phoneNumber?: string | null;
  supportEmail?: string | null;
  receiptFooter?: string | null;
}

export interface UpdateDeveloperModeInput {
  enabled: boolean;
}

export interface BusinessMember {
  membershipId: string;
  userId: string;
  email: string;
  username: string;
  firstName: string | null;
  lastName: string | null;
  avatar: string | null;
  role: BusinessMembershipRole;
  status: BusinessMembershipStatus;
  isDefault: boolean;
  joinedAt: string;
}

export interface BusinessInvitation {
  id: string;
  businessId: string;
  email: string;
  role: BusinessMembershipRole;
  status: BusinessInvitationStatus;
  invitedByUserId: string | null;
  invitedByName: string | null;
  expiresAt: string;
  createdAt: string;
  acceptedAt: string | null;
  revokedAt: string | null;
}

export interface BusinessInvitationPreview {
  businessId: string;
  businessName: string;
  email: string;
  role: BusinessMembershipRole;
  status: BusinessInvitationStatus;
  invitedByName: string | null;
  expiresAt: string;
}

export interface CreateBusinessInvitationInput {
  email: string;
  role: BusinessMembershipRole;
}

export interface UpdateBusinessMemberRoleInput {
  role: BusinessMembershipRole;
}

export interface UpdateBusinessMemberStatusInput {
  status: Extract<BusinessMembershipStatus, "ACTIVE" | "SUSPENDED">;
}

export interface AcceptBusinessInvitationInput {
  token: string;
}

export interface AcceptBusinessInvitationResponse {
  message: string;
  invitation: BusinessInvitation;
  businessContext: BusinessContext;
}
