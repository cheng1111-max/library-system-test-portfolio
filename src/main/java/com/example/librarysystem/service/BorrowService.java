package com.example.librarysystem.service;

import com.example.librarysystem.utils.Result;

public interface BorrowService {
    Result borrowBook(Integer readerId, Integer bookId);
    Result returnBook(Integer borrowId);
    Result renewBook(Integer borrowId);
    Result remindOverdueReaders();
}