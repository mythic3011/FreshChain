import { fireEvent, screen } from "@testing-library/react";
import { renderWithProviders } from "@test/render";
import { describe, expect, it, vi } from "vitest";
import { PageStateLoading } from "./PageStateLoading";
import { PageStateEmpty } from "./PageStateEmpty";
import { PageStateError } from "./PageStateError";

describe("Page states", () => {
  it("exposes loading busy semantics", () => {
    renderWithProviders(<PageStateLoading label="Loading inventory" />);
    expect(screen.getByRole("status")).toHaveAttribute("aria-busy", "true");
    expect(screen.getByText("Loading inventory")).toBeInTheDocument();
  });

  it("renders empty state with CTA", () => {
    const onAction = vi.fn();
    renderWithProviders(
      <PageStateEmpty
        title="No records"
        description="Add records to continue"
        actionLabel="Create"
        onAction={onAction}
      />
    );

    fireEvent.click(screen.getByRole("button", { name: "Create" }));
    expect(onAction).toHaveBeenCalledTimes(1);
  });

  it("calls retry callback from error state", () => {
    const onRetry = vi.fn();
    renderWithProviders(<PageStateError message="Failed" onRetry={onRetry} />);

    fireEvent.click(screen.getByRole("button", { name: "Retry" }));
    expect(onRetry).toHaveBeenCalledTimes(1);
  });
});
