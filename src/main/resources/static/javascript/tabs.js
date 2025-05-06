function openTab(e, tabName) {
    let i;
    let tabContent;
    let tabLinks;

    tabLinks = document.getElementsByClassName("tab-links");
    tabContent = document.getElementsByClassName("tab-content");

    for (i = 0; i < tabLinks.length; i++) {
        tabContent[i].style.display = "none";
    }

    for (i = 0; i < tabLinks.length; i++) {
        tabLinks[i].className = tabLinks[i].className.replace(" active", "");
    }

    var elements = document.getElementsByClassName("tab-" + tabName);
    for (let element of elements) {
        element.classList.add("active");
    }

    document.getElementById(tabName).style.display = "block";

    const url = new URL(window.location.href);
    url.searchParams.set('tab', tabName.toLowerCase());
    window.history.pushState({ path: url.toString() }, '', url.toString())
}

document.addEventListener('DOMContentLoaded', () => {
    const params = new URLSearchParams(window.location.search);
    const tabName = params.get('tab');
    console.log("DOMContentLoaded triggered, checking tab name: ", tabName);

    if (tabName !== null) {
        console.log("Attempting to open tab:", tabName);
        const tabElement = document.getElementById(tabName);
        if (tabElement) {
            console.log("Tab element found:", tabElement);
            openTab(event, tabName);
            return;
        }
    }
    document.getElementById("defaultOpen").click();
});
