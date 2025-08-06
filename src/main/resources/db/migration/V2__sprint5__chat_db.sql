CREATE TABLE chat_channel
(
    id            BIGINT AUTO_INCREMENT NOT NULL,
    name          VARCHAR(255) NOT NULL,
    renovation_id BIGINT NULL,
    CONSTRAINT pk_chatchannel PRIMARY KEY (id)
);

CREATE TABLE chat_channel_member
(
    channel_id BIGINT NOT NULL,
    member_id  BIGINT NOT NULL
);

CREATE TABLE chat_message
(
    id         BIGINT AUTO_INCREMENT NOT NULL,
    content    VARCHAR(255) NOT NULL,
    timestamp  datetime     NOT NULL,
    channel_id BIGINT NULL,
    sender_id  BIGINT NULL,
    CONSTRAINT pk_chatmessage PRIMARY KEY (id)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

ALTER TABLE chat_channel
    ADD CONSTRAINT FK_CHATCHANNEL_ON_RENOVATION FOREIGN KEY (renovation_id) REFERENCES renovation (id);

ALTER TABLE chat_message
    ADD CONSTRAINT FK_CHATMESSAGE_ON_CHANNEL FOREIGN KEY (channel_id) REFERENCES chat_channel (id);

ALTER TABLE chat_message
    ADD CONSTRAINT FK_CHATMESSAGE_ON_SENDER FOREIGN KEY (sender_id) REFERENCES renovation_user (id);

ALTER TABLE chat_channel_member
    ADD CONSTRAINT fk_chachamem_on_chat_channel FOREIGN KEY (channel_id) REFERENCES chat_channel (id);

ALTER TABLE chat_channel_member
    ADD CONSTRAINT fk_chachamem_on_user FOREIGN KEY (member_id) REFERENCES renovation_user (id);