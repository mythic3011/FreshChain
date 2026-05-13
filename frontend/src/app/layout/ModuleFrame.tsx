import type { ReactNode } from "react";
import { moduleTitle, type ModuleKey } from "@shared/routing";
import type { SessionUser } from "@shared/api";

export function ModuleFrame({
  module,
  user,
  subtitle,
  children,
}: {
  module: ModuleKey;
  user: SessionUser;
  subtitle: string;
  children: ReactNode;
}) {
  return (
    <main className="app-main">
      <section className="module-card">
        <span className="module-badge">{moduleTitle(module)}</span>
        <h1 className="module-title">
          {moduleTitle(module)} <span className="script-accent">workspace</span>
        </h1>
        <p className="module-copy">{subtitle}</p>
        <p className="module-copy">
          Operator: <strong>{user.username}</strong> ({user.role})
        </p>
      </section>
      <section className="module-section">{children}</section>
    </main>
  );
}
