CREATE TABLE category (
                          id          BIGINT       NOT NULL AUTO_INCREMENT,
                          name        VARCHAR(100) NOT NULL,
                          description VARCHAR(255),
                          PRIMARY KEY (id),
                          CONSTRAINT uk_category_name UNIQUE (name)
);

CREATE TABLE image_upload (
                              id           BIGINT       NOT NULL AUTO_INCREMENT,
                              filename     VARCHAR(255) NOT NULL,
                              ai_provider  VARCHAR(50)  NOT NULL,
                              raw_response TEXT,
                              processed_at DATETIME(6)  NOT NULL,
                              status       VARCHAR(20)  NOT NULL,
                              PRIMARY KEY (id)
);

CREATE TABLE transactions (
                              id               BIGINT         NOT NULL AUTO_INCREMENT,
                              transaction_date DATE           NOT NULL,
                              amount           DECIMAL(10, 2) NOT NULL,
                              description      VARCHAR(255)   NOT NULL,
                              category_id      BIGINT,
                              type             VARCHAR(10)    NOT NULL,
                              status           VARCHAR(20)    NOT NULL,
                              source           VARCHAR(10)    NOT NULL,
                              image_upload_id  BIGINT,
                              created_at       DATETIME(6)    NOT NULL,
                              PRIMARY KEY (id),
                              CONSTRAINT fk_transactions_category
                                  FOREIGN KEY (category_id) REFERENCES category (id),
                              CONSTRAINT fk_transactions_image_upload
                                  FOREIGN KEY (image_upload_id) REFERENCES image_upload (id)
);

CREATE INDEX idx_transactions_date ON transactions (transaction_date);
CREATE INDEX idx_transactions_category ON transactions (category_id);