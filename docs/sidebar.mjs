const root = "rexholograms";

export const rexholograms = {
  label: "RexHolograms",
  items: [
    { label: "Overview", slug: root },
    {
      label: "Getting started",
      items: [
        { label: "Installation", slug: `${root}/getting-started/installation` },
      ],
    },
    {
      label: "Configuration",
      items: [
        { label: "Settings", slug: `${root}/configuration/overview` },
        { label: "Animations", slug: `${root}/configuration/animations` },
      ],
    },
    {
      label: "Guides",
      items: [
        { label: "Lines", slug: `${root}/guides/lines` },
      ],
    },
    {
      label: "Reference",
      items: [
        { label: "Commands", slug: `${root}/reference/commands` },
        { label: "Permissions", slug: `${root}/reference/permissions` },
      ],
    },
  ],
};
