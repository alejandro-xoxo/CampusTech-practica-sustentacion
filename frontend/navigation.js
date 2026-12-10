const viewsByRole = {
    ADMIN: ["workshops", "users"],
    USER: ["workshops", "enrollments"],
};

const navigationLinks = document.querySelectorAll("#role-navigation a");
const viewPanels = document.querySelectorAll("[data-view-panel]");

export function renderNavigation(role) {
    const allowedViews = viewsByRole[role] ?? [];
    const requestedView = window.location.hash.slice(1);
    const activeView = allowedViews.includes(requestedView) ? requestedView : allowedViews[0];

    if (activeView && activeView !== requestedView) {
        window.history.replaceState(null, "", `#${activeView}`);
    }

    for (const link of navigationLinks) {
        const view = link.hash.slice(1);
        link.parentElement.hidden = !allowedViews.includes(view);
        if (view === activeView) {
            link.setAttribute("aria-current", "page");
        } else {
            link.removeAttribute("aria-current");
        }
    }

    for (const panel of viewPanels) {
        panel.hidden = panel.id !== activeView;
    }
}
