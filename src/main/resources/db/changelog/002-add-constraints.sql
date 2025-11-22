--liquibase formatted sql

--changeset petshelter:5
ALTER TABLE pets
    ADD CONSTRAINT fk_pets_breed
    FOREIGN KEY (breed_id) REFERENCES breeds(id);

--changeset petshelter:6
ALTER TABLE adoption_applications
    ADD CONSTRAINT fk_applications_pet
    FOREIGN KEY (pet_id) REFERENCES pets(id);

--changeset petshelter:7
ALTER TABLE adoption_applications
    ADD CONSTRAINT fk_applications_adopter
    FOREIGN KEY (adopter_id) REFERENCES adopters(id);

--changeset petshelter:8
CREATE INDEX idx_pets_breed_id ON pets(breed_id);

--changeset petshelter:9
CREATE INDEX idx_pets_status ON pets(status);

--changeset petshelter:10
CREATE INDEX idx_pets_age ON pets(age);

--changeset petshelter:11
CREATE INDEX idx_applications_pet_id ON adoption_applications(pet_id);

--changeset petshelter:12
CREATE INDEX idx_applications_adopter_id ON adoption_applications(adopter_id);

--changeset petshelter:13
CREATE INDEX idx_applications_status ON adoption_applications(status);

--changeset petshelter:14
CREATE INDEX idx_adopters_email ON adopters(email);
