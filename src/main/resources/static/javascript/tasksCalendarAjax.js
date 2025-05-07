const bindCalendarNavigation = () => {
    document.querySelectorAll(".month-nav").forEach(button => {
        button.addEventListener("click", () => {
            const month = button.getAttribute("data-month");
            const year = button.getAttribute("data-year");
            loadCalendar(year, month);
        });
    });
}

const loadCalendar = (year, month) => {
    // Find everything up to and including /myRenovations/{id}
    const pathname = window.location.pathname;
    const match = pathname.match(/^(.*\/myRenovations\/\d+)/);

    const searchParams = new URLSearchParams(window.location.search)
    const baseUrl = match[1]
    const ajaxBaseUrl = `${baseUrl}/tasks-calendar`;
    const ajaxSearchParams = new URLSearchParams();
    if (month !== null) {
        searchParams.set("month", month);
        ajaxSearchParams.set("month", month);
    }
    if (year !== null) {
        searchParams.set("year", year);
        ajaxSearchParams.set("year", year);
    }

    fetch(`${ajaxBaseUrl}?${searchParams.toString()}`)
        .then(response => response.text())
        .then(html => {
            document.getElementById("calendar").innerHTML = html;
            window.history.pushState({}, "", `${baseUrl}?${searchParams.toString()}`);
            bindCalendarNavigation();
        });
}

document.addEventListener("DOMContentLoaded", (event) => {
    const searchParams = new URLSearchParams(window.location.search)
    const year = searchParams.get("year")
    const month = searchParams.get("month")
    loadCalendar(year, month)
})