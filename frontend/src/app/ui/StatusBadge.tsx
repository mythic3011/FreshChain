import { Badge } from "@mantine/core";

type StatusTone = "green" | "yellow" | "red" | "blue" | "gray";

export function StatusBadge({ value }: { value: string }) {
  const normalized = normalizeStatus(value);
  return (
    <Badge color={statusTone(normalized)} variant="light">
      {displayStatusLabel(value)}
    </Badge>
  );
}

function normalizeStatus(value: string): string {
  return value.trim().toLowerCase();
}

function displayStatusLabel(value: string): string {
  const normalized = normalizeStatus(value);
  if (!normalized) {
    return "Unknown";
  }

  const labels: Record<string, string> = {
    pending: "Pending",
    approved: "Approved",
    rejected: "Rejected",
    cancelled: "Cancelled",
    canceled: "Canceled",
    delivering: "Delivering",
    delivered: "Completed",
    completed: "Completed",
    inprogress: "In progress",
    "in-progress": "In progress",
    "in progress": "In progress",
    low: "Low",
    medium: "Medium",
    high: "High",
    critical: "Critical",
    normal: "Normal",
    queued: "Queued",
    running: "Running",
    active: "Active",
    processing: "Processing",
    success: "Success",
    failed: "Failed",
    error: "Error",
    resolved: "Resolved",
    open: "Open",
    sent: "Sent",
  };

  return labels[normalized] ?? normalized.charAt(0).toUpperCase() + normalized.slice(1);
}

function statusTone(value: string): StatusTone {
  if (["ready", "completed", "approved", "normal", "success", "resolved"].includes(value)) {
    return "green";
  }
  if (["pending", "low", "queued", "in progress", "in-progress", "active", "processing"].includes(value)) {
    return "yellow";
  }
  if (["rejected", "cancelled", "canceled", "failed", "critical", "error"].includes(value)) {
    return "red";
  }
  if (["running", "open", "sent"].includes(value)) {
    return "blue";
  }
  return "gray";
}
