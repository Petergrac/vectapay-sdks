export interface UserBusinessSummary {
  id: string;
  name: string;
  phoneNumber?: string | null;
  logoUrl?: string | null;
  subscriptionTier: string;
}

export interface User {
  id: string;
  username: string;
  email: string;
  phoneNumber?: string;
  businessName?: string;
  defaultBusinessId?: string;
  defaultBusiness?: UserBusinessSummary;
  firstName?: string;
  lastName?: string;
  platformRole: string;
  avatar?: string;
  isActive: boolean;
  isEmailVerified: boolean;
  lastLoginAt?: Date | null;
  createdAt: Date;
  updatedAt: Date;
  fullName: string;
}
