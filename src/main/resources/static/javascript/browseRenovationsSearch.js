const ONLY_MINE_PARAM_NAME = "onlyMine"

document.addEventListener('DOMContentLoaded', () => {
    const checkbox = document.getElementById("show-my-renovations-checkbox");
    if (checkbox) {
        checkbox.addEventListener('change', (event) => {
            const onlyMineSelected = event.target.checked
            updateOnlyMineParam(onlyMineSelected)
        })
    }
})

const updateOnlyMineParam = (onlyMine) => {
    const params = new URLSearchParams(window.location.search);

    if (onlyMine) {
        params.set(ONLY_MINE_PARAM_NAME, 'true');
    } else {
        params.delete(ONLY_MINE_PARAM_NAME)
    }

    // triggers reload with updated param
    window.location.search = params.toString();
}