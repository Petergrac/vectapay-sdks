export interface MfaStatusDto {
  enabled: boolean;
}

export interface MfaEnrollmentDto {
  secret: string;
  otpauthUrl: string;
  qrCodeDataUrl: string;
}

export interface StartMfaEnrollmentInput {
  password: string;
}

export interface ConfirmMfaEnrollmentInput {
  code: string;
}

export interface MfaEnrollmentConfirmedDto {
  backupCodes: string[];
}

export interface DisableMfaInput {
  password: string;
}

/** Posts the still-on-screen backup codes to `auth/mfa/enroll/backup-codes/pdf`, which verifies
 *  them against the stored bcrypt hashes and renders them as a branded PDF download. */
export interface DownloadMfaBackupCodesInput {
  codes: string[];
}

export type MfaMethod = "totp" | "email_otp";

export interface LoginResult {
  mfaRequired: boolean;
  mfaMethod?: MfaMethod;
  mfaToken?: string;
  /** Only present outside production — the code itself, so local dev/tests can complete the
   *  email-OTP challenge without a real inbox. */
  previewCode?: string | null;
  message?: string;
}

export interface ResendMfaEmailOtpInput {
  mfaToken: string;
}

export interface ResendMfaEmailOtpResult {
  mfaToken: string;
  previewCode?: string | null;
}
