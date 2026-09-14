package com.example.service;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.example.dto.UserResponse;
import com.example.entity.Contact;
import com.example.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "username", target = "name")
    @Mapping(source = "dateOfBirth", target = "dob")
    @Mapping(target = "password", ignore = true)
    @Mapping(source = "contacts", target = "mob", qualifiedByName = "getPhones")
    @Mapping(source = "contacts", target = "emailId", qualifiedByName = "getEmails")
    UserResponse toUserResponse(User user);

    @Named("getPhones")
    static Set<String> getPhones(Set<Contact> contacts) {

        if (contacts == null || contacts.isEmpty()) {
            return Collections.emptySet();
        }

        return contacts.stream()
                .map(Contact::getMobileNumber)
                .filter(phone -> phone != null && !phone.isBlank())
                .map(UserMapper::maskPhone)
                .collect(Collectors.toSet());
    }

    @Named("getEmails")
    static Set<String> getEmails(Set<Contact> contacts) {

        if (contacts == null || contacts.isEmpty()) {
            return Collections.emptySet();
        }

        return contacts.stream()
                .map(Contact::getEmail)
                .filter(email -> email != null && !email.isBlank())
                .collect(Collectors.toSet());
    }

    static String maskPhone(String phone) {

        if (phone == null || phone.length() <= 4) {
            return phone;
        }

        return phone.replaceAll("\\d(?=\\d{3})", "*");
    }
}