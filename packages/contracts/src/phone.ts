export const KENYAN_PHONE_REGEX = /^254[17]\d{8}$/;

export function normalizeKenyanPhoneNumber(phone: string): string | null {
  const cleaned = phone.replace(/[\s\-()+]/g, "").trim();

  if (!cleaned) return null;

  if (KENYAN_PHONE_REGEX.test(cleaned)) {
    return cleaned;
  }

  if (/^0[17]\d{8}$/.test(cleaned)) {
    return `254${cleaned.slice(1)}`;
  }

  if (/^[17]\d{8}$/.test(cleaned)) {
    return `254${cleaned}`;
  }

  return null;
}

export function isValidKenyanPhoneNumber(phone: string): boolean {
  return normalizeKenyanPhoneNumber(phone) !== null;
}
