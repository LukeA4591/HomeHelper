
async function getMentions() {
    return fetch(baseUrl + '/getMentions');
}

document.addEventListener('DOMContentLoaded', async () => {
    let mentions = await getMentions();
    console.log(mentions);
});
