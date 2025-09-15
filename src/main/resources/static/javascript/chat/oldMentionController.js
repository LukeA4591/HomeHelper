export class oldMentionController {
    constructor() {
        this.mentions = fetch(baseUrl + "/getMentions");
        this.mentions.then(() => {
            console.log(this.mentions);
        })
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new oldMentionController();
});