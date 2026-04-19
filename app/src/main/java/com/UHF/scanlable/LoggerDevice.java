package com.UHF.scanlable;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LoggerDevice {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);
    private static final SimpleDateFormat FILE_DATE_FORMAT = new SimpleDateFormat("dd-MM-yyyy", Locale.US);

    public static void writeLog(Context context, String message) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            writeLogWithMediaStore(context, message);
        } else {
            writeLogLegacy(context, message);
        }
    }

    // Generate log file name based on current date
    private static String getLogFileName() {
        String dateString = FILE_DATE_FORMAT.format(new Date());
        return dateString + "(RFID-logs).txt";
    }

    // ✅ Fixed for Android 10+ — Properly finds and appends to date-specific file
    @androidx.annotation.RequiresApi(api = Build.VERSION_CODES.Q)
    private static void writeLogWithMediaStore(Context context, String message) {
        ContentResolver resolver = context.getContentResolver();
        Uri fileUri = null;
        String currentLogFileName = getLogFileName();

        try {
            // 🔍 Step 1: Query to find existing file for today's date
            Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
            String[] projection = {
                    MediaStore.Downloads._ID,
                    MediaStore.Downloads.DISPLAY_NAME,
                    MediaStore.Downloads.RELATIVE_PATH
            };

            // More specific query to find the exact file in Downloads directory
            String selection = MediaStore.Downloads.DISPLAY_NAME + " = ? AND " +
                    MediaStore.Downloads.RELATIVE_PATH + " = ?";
            String[] selectionArgs = {
                    currentLogFileName,
                    Environment.DIRECTORY_DOWNLOADS + "/"
            };

            try (Cursor cursor = resolver.query(collection, projection, selection, selectionArgs, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idIndex = cursor.getColumnIndex(MediaStore.Downloads._ID);
                    if (idIndex != -1) {
                        long id = cursor.getLong(idIndex);
                        fileUri = Uri.withAppendedPath(collection, String.valueOf(id));
                        Log.d("LoggerDevice", "Found existing file: " + currentLogFileName + " with URI: " + fileUri);
                    }
                }
            }

            // ➕ Step 2: If not found, create new file for today
            if (fileUri == null) {
                Log.d("LoggerDevice", "Creating new log file: " + currentLogFileName);
                ContentValues contentValues = new ContentValues();
                contentValues.put(MediaStore.Downloads.DISPLAY_NAME, currentLogFileName);
                contentValues.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
                contentValues.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                fileUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (fileUri == null) {
                    Log.e("LoggerDevice", "Failed to create log file: " + currentLogFileName);
                    writeLogToFallback(context, message);
                    return;
                }
            }

            // ✍️ Step 3: Append log line to today's file
            String logLine = DATE_FORMAT.format(new Date()) + " | " + message + "\n";

            // Use "wa" mode for append (write append)
            try (OutputStream os = resolver.openOutputStream(fileUri, "wa");
                 OutputStreamWriter osw = new OutputStreamWriter(os);
                 BufferedWriter writer = new BufferedWriter(osw)) {
                writer.write(logLine);
                writer.flush();
                Log.d("LoggerDevice", "Successfully appended to: " + currentLogFileName);
            }

        } catch (Exception e) {
            Log.e("LoggerDevice", "MediaStore append failed for file: " + currentLogFileName, e);
            writeLogToFallback(context, message);
        }
    }

    // For Android 9 and below — Uses legacy external storage with date-specific files
    private static void writeLogLegacy(Context context, String message) {
        String currentLogFileName = getLogFileName();

        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                if (!downloadsDir.mkdirs()) {
                    Log.e("LoggerDevice", "Failed to create downloads directory");
                    writeLogToFallback(context, message);
                    return;
                }
            }

            File logFile = new File(downloadsDir, currentLogFileName);
            String logLine = DATE_FORMAT.format(new Date()) + " | " + message + "\n";

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
                writer.write(logLine);
                writer.flush();
                Log.d("LoggerDevice", "Successfully appended to legacy file: " + currentLogFileName);
            }

        } catch (IOException e) {
            Log.e("LoggerDevice", "Legacy write failed for file: " + currentLogFileName, e);
            writeLogToFallback(context, message);
        }
    }

    // Fallback: Write to app-specific external or internal storage with date-specific files
    private static void writeLogToFallback(Context context, String message) {
        String currentLogFileName = getLogFileName();

        try {
            File path = context.getExternalFilesDir(null);
            if (path == null) {
                path = context.getFilesDir(); // Internal storage
            }

            File logFile = new File(path, currentLogFileName);
            String logLine = DATE_FORMAT.format(new Date()) + " | " + message + "\n";

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
                writer.write(logLine);
                writer.flush();
                Log.d("LoggerDevice", "Successfully appended to fallback file: " + currentLogFileName);
            }

        } catch (IOException e) {
            Log.e("LoggerDevice", "Fallback write failed for file: " + currentLogFileName, e);
        }
    }

    // Optional: Method to get today's log file path (useful for reading or managing logs)
    public static String getTodayLogFilePath(Context context) {
        String currentLogFileName = getLogFileName();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // For Android 10+, files are in Downloads collection
            return Environment.DIRECTORY_DOWNLOADS + File.separator + currentLogFileName;
        } else {
            // For older Android versions
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            return new File(downloadsDir, currentLogFileName).getAbsolutePath();
        }
    }

    // Optional: Method to get today's log file name
    public static String getTodayLogFileName() {
        return getLogFileName();
    }

    // Optional: Method to clean up duplicate files (call this occasionally)
    public static void cleanupDuplicateFiles(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cleanupDuplicateFilesMediaStore(context);
        } else {
            cleanupDuplicateFilesLegacy(context);
        }
    }

    @androidx.annotation.RequiresApi(api = Build.VERSION_CODES.Q)
    private static void cleanupDuplicateFilesMediaStore(Context context) {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;

        try {
            // Find all files that match our pattern but have (1), (2), etc.
            String selection = MediaStore.Downloads.DISPLAY_NAME + " LIKE ? AND " +
                    MediaStore.Downloads.RELATIVE_PATH + " = ?";
            String[] selectionArgs = {
                    "%-%(RFID-logs)%(%)%.txt",
                    Environment.DIRECTORY_DOWNLOADS + "/"
            };

            try (Cursor cursor = resolver.query(collection,
                    new String[]{MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME},
                    selection, selectionArgs, null)) {

                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        @SuppressLint("Range") String fileName = cursor.getString(cursor.getColumnIndex(MediaStore.Downloads.DISPLAY_NAME));
                        @SuppressLint("Range") long id = cursor.getLong(cursor.getColumnIndex(MediaStore.Downloads._ID));

                        // Check if this is a duplicate file (contains parentheses with numbers)
                        if (fileName.matches(".*\\(\\d+\\)\\.txt$")) {
                            Uri deleteUri = Uri.withAppendedPath(collection, String.valueOf(id));
                            int deleted = resolver.delete(deleteUri, null, null);
                            if (deleted > 0) {
                                Log.d("LoggerDevice", "Cleaned up duplicate file: " + fileName);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e("LoggerDevice", "Error cleaning up duplicate files", e);
        }
    }

    private static void cleanupDuplicateFilesLegacy(Context context) {
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (downloadsDir.exists()) {
            File[] files = downloadsDir.listFiles((dir, name) -> name.matches(".*\\(\\d+\\)\\(RFID-logs\\)\\.txt$"));
            if (files != null) {
                for (File file : files) {
                    if (file.delete()) {
                        Log.d("LoggerDevice", "Cleaned up duplicate file: " + file.getName());
                    }
                }
            }
        }
    }
}