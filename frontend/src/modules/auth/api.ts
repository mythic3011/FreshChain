import { fetchSession } from "@shared/api";

export async function getSessionState() {
  return fetchSession();
}
