CREATE TABLE IF NOT EXISTS SPRING_AI_CHAT_MEMORY (
    conversation_id VARCHAR(36) NOT NULL,
    content TEXT NOT NULL,
    type ENUM('USER', 'ASSISTANT', 'SYSTEM', 'TOOL') NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_TIMESTAMP_IDX (conversation_id, timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO renovation_user (id, fname, lname, email, password, image, activated)
VALUES (NEXTVAL(renovation_user_seq), 'BrickAI', '', 'brickai@brickaimail.com', '', 'images/BrickAI.png', 1);

INSERT INTO chat_channel_member (channel_id, member_id)
SELECT c.id AS channel_id, u.id AS member_id
FROM chat_channel c
         JOIN renovation_user u ON u.email = 'brickai@brickaimail.com'
WHERE c.id NOT IN (
    SELECT channel_id
    FROM chat_channel_member
    WHERE member_id = u.id
);