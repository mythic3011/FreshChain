import { Button, Group, Paper } from "@mantine/core";
import { Link } from "react-router-dom";

type SectionItem = {
  key: string;
  label: string;
};

export function ModuleSectionNav({
  basePath,
  pathname,
  sections,
}: {
  basePath: string;
  pathname: string;
  sections: ReadonlyArray<SectionItem>;
}) {
  return (
    <Paper withBorder radius="xl" className="module-section-nav" p="xs">
      <Group gap="xs" wrap="wrap">
        {sections.map((section) => {
          const target = `${basePath}/${section.key}`;
          const active = pathname === basePath || pathname === target;
          return (
            <Button key={section.key} component={Link} to={target} variant={active ? "filled" : "light"} size="xs" radius="xl">
              {section.label}
            </Button>
          );
        })}
      </Group>
    </Paper>
  );
}
