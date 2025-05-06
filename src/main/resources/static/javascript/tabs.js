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

    document.getElementById(tabName).style.display = "block";
    e.currentTarget.className += " active";
}

document.getElementById("defaultOpen").click();