-- Sample data for Pet Shelter Management System

-- Insert Breeds
INSERT INTO breeds (name, size) VALUES
  ('Labrador', 'LARGE'),
  ('Beagle', 'SMALL'),
  ('Golden Retriever', 'LARGE'),
  ('Chihuahua', 'SMALL'),
  ('German Shepherd', 'LARGE'),
  ('Poodle', 'MEDIUM'),
  ('Bulldog', 'MEDIUM'),
  ('Dachshund', 'SMALL');

-- Insert Pets
INSERT INTO pets (name, breed_id, age, description, status, arrival_date) VALUES
  ('Max', 1, 3, 'Friendly and energetic Labrador. Loves to play fetch and swim.', 'AVAILABLE', '2024-01-10'),
  ('Buddy', 2, 5, 'Calm and loving Beagle. Great with children.', 'AVAILABLE', '2024-01-12'),
  ('Charlie', 3, 2, 'Playful Golden Retriever puppy. Needs training.', 'AVAILABLE', '2024-01-15'),
  ('Lucy', 4, 4, 'Small but brave Chihuahua. Indoor pet preferred.', 'AVAILABLE', '2024-01-18'),
  ('Rocky', 5, 6, 'Loyal German Shepherd. Excellent guard dog.', 'AVAILABLE', '2024-01-20'),
  ('Daisy', 6, 3, 'Smart and elegant Poodle. Hypoallergenic coat.', 'AVAILABLE', '2024-01-22'),
  ('Duke', 7, 4, 'Gentle Bulldog. Low energy, perfect for apartments.', 'SICK', '2024-01-25'),
  ('Bella', 8, 2, 'Cute Dachshund. Loves cuddling and treats.', 'AVAILABLE', '2024-01-28');

-- Insert Adopters
INSERT INTO adopters (first_name, last_name, email, phone, address) VALUES
  ('John', 'Doe', 'john.doe@example.com', '+1234567890', '123 Main St, New York, NY 10001'),
  ('Jane', 'Smith', 'jane.smith@example.com', '+9876543210', '456 Oak Ave, Los Angeles, CA 90001'),
  ('Bob', 'Johnson', 'bob.johnson@example.com', '+5555555555', '789 Elm St, Houston, TX 77001'),
  ('Alice', 'Williams', 'alice.williams@example.com', '+3334445555', '321 Pine St, Chicago, IL 60601'),
  ('Michael', 'Brown', 'michael.brown@example.com', '+7778889999', '654 Maple Dr, Phoenix, AZ 85001');

-- Insert some sample adoption applications
INSERT INTO adoption_applications (pet_id, adopter_id, status, application_date, decision_date, decision_reason) VALUES
  (1, 1, 'PENDING', '2024-01-30', NULL, NULL),
  (3, 2, 'APPROVED', '2024-01-28', '2024-01-29', 'Perfect match - experienced with Golden Retrievers'),
  (5, 3, 'PENDING', '2024-01-31', NULL, NULL),
  (2, 4, 'REJECTED', '2024-01-26', '2024-01-27', 'Insufficient yard space for an active Beagle'),
  (8, 5, 'CANCELLED', '2024-01-25', NULL, NULL);

-- Update adopted pet status
UPDATE pets SET status = 'ADOPTED' WHERE id = 3;
