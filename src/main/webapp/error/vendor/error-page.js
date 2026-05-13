(function () {
  const config = window.ERROR_PAGE_CONFIG || {};

  const root = document.getElementById("error-root");
  if (!root) {
    return;
  }

  const title = config.title || "Something went wrong";
  const message = config.message || "Please try again later.";
  const actions = Array.isArray(config.actions) ? config.actions : [];

  const actionHtml = actions
    .map(function (action) {
      const href = action.href || "../app/";
      const label = action.label || "Continue";
      const kind = action.kind === "secondary" ? "secondary" : "primary";
      const style =
        kind === "secondary"
          ? "inline-flex items-center justify-center px-4 py-2 rounded-md bg-white text-slate-800 border border-slate-300 no-underline"
          : "inline-flex items-center justify-center px-4 py-2 rounded-md bg-slate-800 text-white no-underline";
      return '<a href="' + href + '" class="' + style + '">' + label + "</a>";
    })
    .join("");

  root.innerHTML =
    '<main class="w-[min(560px,100%)] text-center px-6 py-10 bg-white rounded-xl shadow-sm border border-slate-200">' +
    '<h1 class="m-0 mb-3 text-[2rem] font-semibold">' +
    title +
    "</h1>" +
    '<p class="m-0 mb-6 leading-relaxed text-slate-600">' +
    message +
    "</p>" +
    '<div class="flex flex-wrap gap-3 justify-center">' +
    actionHtml +
    "</div>" +
    "</main>";
})();
