package util;

import exceptions.InvalidFileFormatException;
import model.Submission;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Handles saving uploaded files to storage/uploads/ and serializing Submission
 * audit objects to storage/archive/.
 */
public class FileArchiver {

    public static final String UPLOADS_DIR = "storage/uploads";
    public static final String ARCHIVE_DIR = "storage/archive";
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB limit
    public static final List<String> ALLOWED_EXTENSIONS = List.of("pdf", "zip", "txt", "java", "docx", "tar", "gz");

    public FileArchiver() {
        new File(UPLOADS_DIR).mkdirs();
        new File(ARCHIVE_DIR).mkdirs();
    }

    /**
     * Validates file format and copies to storage/uploads/.
     */
    public String saveUploadedFile(File sourceFile, int studentId, int assignmentId) throws InvalidFileFormatException, IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            throw new InvalidFileFormatException("No file selected or file does not exist.");
        }

        String name = sourceFile.getName();
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            throw new InvalidFileFormatException("File must have a valid extension.");
        }

        String ext = name.substring(dot + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new InvalidFileFormatException("Disallowed file type: ." + ext + ". Allowed: " + ALLOWED_EXTENSIONS);
        }

        if (sourceFile.length() > MAX_FILE_SIZE) {
            throw new InvalidFileFormatException("File size exceeds 10 MB limit (" + (sourceFile.length() / (1024 * 1024)) + " MB).");
        }

        new File(UPLOADS_DIR).mkdirs();
        String savedFileName = "sub_" + assignmentId + "_" + studentId + "_" + System.currentTimeMillis() + "." + ext;
        Path target = Paths.get(UPLOADS_DIR, savedFileName);
        Files.copy(sourceFile.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }

    /**
     * Serializes a Submission object to disk as an independent audit record.
     */
    public String archiveSubmission(Submission submission) throws IOException {
        new File(ARCHIVE_DIR).mkdirs();
        String fileName = "audit_sub_" + submission.getId() + "_" + System.currentTimeMillis() + ".ser";
        Path target = Paths.get(ARCHIVE_DIR, fileName);

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(target.toFile()))) {
            oos.writeObject(submission);
        }
        return target.toString();
    }

    /**
     * Reads a serialized Submission object from disk.
     */
    public Submission loadArchivedSubmission(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            return (Submission) ois.readObject();
        }
    }
}
