export function generateEntityId(prefix: string, existing: string[]): string {
  const max = existing.reduce((current, raw) => {
    const value = raw.trim();
    if (!value.startsWith(prefix)) {
      return current;
    }
    const suffix = value.slice(prefix.length);
    const numeric = Number.parseInt(suffix, 10);
    if (Number.isNaN(numeric)) {
      return current;
    }
    return Math.max(current, numeric);
  }, 0);

  return `${prefix}${String(max + 1).padStart(3, "0")}`;
}
