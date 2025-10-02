package com.itccloud.mwccdc.service;

import com.itccloud.mwccdc.model.Person;
import com.itccloud.mwccdc.model.Address;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class PersonService {
    
    public List<Person> getAllPersons() {
        List<Person> persons = new ArrayList<>();
        String csvFile = "src/main/resources/persons2.csv";

        CSVFormat csvFormat = CSVFormat.DEFAULT.withIgnoreSurroundingSpaces();

        try (FileReader reader = new FileReader(csvFile);
             CSVParser csvParser = CSVParser.parse(reader, csvFormat)) {

            for (CSVRecord record : csvParser) {
                if (record.size() < 4) {
                    System.err.println("Skipping invalid record (insufficient columns): " + record);
                    continue;
                }

                String firstName = record.get(0).trim();
                String lastName = record.get(1).trim();
                String gender = record.get(2).trim();
                String addressField = record.get(3).trim();

                String cleanedAddress = addressField
                    .replaceAll("^\"|\"$", "")
                    .replaceAll("\\s+", " ")
                    .replaceAll("\\s*,\\s*", ",");

                String[] addressParts = cleanedAddress.split(",");
                if (addressParts.length > 4) {
                    StringBuilder streetBuilder = new StringBuilder();
                    for (int i = 0; i < addressParts.length - 3; i++) {
                        streetBuilder.append(addressParts[i]).append(",");
                    }
                    String street = streetBuilder.toString().replaceAll(",$", "").trim();
                    String city = addressParts[addressParts.length - 3].trim();
                    String state = addressParts[addressParts.length - 2].trim();
                    String zipCode = addressParts[addressParts.length - 1].trim();
                    addressParts = new String[]{street, city, state, zipCode};
                }

                if (addressParts.length == 4) {
                    String street = addressParts[0].trim();
                    String city = addressParts[1].trim();
                    String state = addressParts[2].trim();
                    String zipCode = addressParts[3].trim();

                    Address address = new Address(street, city, state, zipCode);
                    Person person = new Person(firstName, lastName, gender, address);
                    persons.add(person);
                } else {
                    System.err.println("Invalid address format in record (expected 4 parts, got " + addressParts.length + "): " + record);
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading CSV file: " + e.getMessage());
        }
        return persons;
    }
}