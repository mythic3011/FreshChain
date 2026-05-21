import { MantineProvider } from "@mantine/core";
import { QueryClientProvider } from "@tanstack/react-query";
import { render, type RenderOptions } from "@testing-library/react";
import type { ReactElement } from "react";
import { theme } from "@app/theme";
import { CommandIntentProvider } from "@app/intent/CommandIntentStore";
import { SearchIndexProvider } from "@app/search/SearchIndexStore";
import { createQueryClient } from "@shared/query";

export function renderWithProviders(ui: ReactElement, options?: RenderOptions) {
  const queryClient = createQueryClient();

  return render(
    <QueryClientProvider client={queryClient}>
      <MantineProvider theme={theme} defaultColorScheme="light">
        <CommandIntentProvider>
          <SearchIndexProvider>
            {ui}
          </SearchIndexProvider>
        </CommandIntentProvider>
      </MantineProvider>
    </QueryClientProvider>,
    options
  );
}
