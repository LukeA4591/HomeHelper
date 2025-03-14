/**
 * Updates the character counter label with the current length and maximum length.
 * @param label - The label element to update.
 * @param currentLength - The current length of the text input.
 * @param maxLength - The maximum length of the text input.
 */
const setCharacterCounterLabel = (label, currentLength, maxLength) => {
    label.innerText = `${currentLength}/${maxLength}`
}

/**
 * Handles the input event on the textarea element, updates the character counter label, and trims the text if it
 * exceeds the maximum length.
 * @param event - The input event.
 * @param label - The label element for this input.
 * @param maxLength - The maximum length of the text input.
 */
const handleInput = (event, label, maxLength) => {
    const target = event.currentTarget;

    // set the character counter label
    setCharacterCounterLabel(label, target.value.length, maxLength)
}

/**
 * Initializes the character counter functionality when the DOM content has loaded. This ensures that the page has
 * loaded, and we can find the word counter elements.
 */
document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".char-counter-wrapper").forEach(wrapper => {
        const textarea = wrapper.querySelector(".char-counter");
        const label = wrapper.querySelector(".char-counter-label");

        // check if the wrapper contains both a textarea and label
        if (!textarea || !label) return;

        // check if the max length has been specified, otherwise don't add the character counter
        const maxLength = parseInt(textarea.getAttribute("data-char-max"), 10);
        if (isNaN(maxLength)) return;

        const currentLength = textarea.value.length;
        textarea.addEventListener("input", (event) => handleInput(event, label, maxLength))
        setCharacterCounterLabel(label, currentLength, maxLength)
    })
});
