let previousUrl, currentUrl;

const setPreviousUrl = (url) => {
    sessionStorage.setItem("previous_url", url);
}

const setCurrentUrl = (url) => {
    sessionStorage.setItem("current_url", url);
}

const getPreviousUrl = () => {
    return sessionStorage.getItem("previous_url");
}

const getCurrentUrl = () => {
    return sessionStorage.getItem("current_url");
}

const goBack = () => {
    window.location.replace(getPreviousUrl());
}

document.addEventListener("DOMContentLoaded", (event) => {
    const currentUrl = getCurrentUrl();
    const newUrl = window.location.href;

    // don't update the previous url if we are on an individual renovation
    // to ensure we can still get back to the search page
    const regex = /^.*\/((myRenovations|renovation)\/\d+.*|browse\/\d+.*|newRenovation)$/; //ChatGPT helped to fix this regex from what it was previously
    if(currentUrl && currentUrl.match(regex) && newUrl.match(regex)) {
        return;
    }

    setPreviousUrl(getCurrentUrl());
    setCurrentUrl(newUrl);
})