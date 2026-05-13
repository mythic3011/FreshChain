export const USER_ERROR_COPY = {
  genericLoad: "We couldn't load this information. Please try again.",
  sessionLoad: "We couldn't verify your sign-in. Please try again.",
} as const;

export function toUserErrorMessage(error: unknown, fallback: string = USER_ERROR_COPY.genericLoad): string {
  if (error instanceof Error && error.message.trim().length > 0) {
    return error.message;
  }
  return fallback;
}
