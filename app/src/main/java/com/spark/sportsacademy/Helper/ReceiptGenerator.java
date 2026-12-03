package com.spark.sportsacademy.Helper;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import com.spark.sportsacademy.Model.PaymentHistoryModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class ReceiptGenerator {

    public static void generateReceipt(Context context,
                                       PaymentHistoryModel payment,
                                       String studentName,
                                       String studentPhone) {

        int pageWidth = 595;   // A4 width @72dpi
        int pageHeight = 842;  // A4 height
        int margin = 40;

        PdfDocument document = new PdfDocument();
        PdfDocument.Page page = document.startPage(
                new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        );

        Canvas canvas = page.getCanvas();

        // Base paints
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint textBold = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lightBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Typography
        text.setColor(Color.parseColor("#111827"));
        text.setTextSize(11);

        textBold.setColor(Color.parseColor("#111827"));
        textBold.setTextSize(12);
        textBold.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        label.setColor(Color.parseColor("#6B7280"));
        label.setTextSize(9);

        // Colors (primary accent: #04447E)
        int accentColor = Color.parseColor("#04447E");
        int lightBgColor = Color.parseColor("#F9FAFB");
        int borderColor = Color.parseColor("#E5E7EB");

        accent.setColor(accentColor);
        lightBg.setColor(lightBgColor);

        linePaint.setColor(borderColor);
        linePaint.setStrokeWidth(1f);

        int y = margin;

        /* ========= TOP BAR (THIN) ========= */
        canvas.drawRect(0, 0, pageWidth, 8, accent);

        /* ========= HEADER BRAND BLOCK ========= */
        y = margin + 10;

        // Logo placeholder circle
        Paint logoCircle = new Paint(Paint.ANTI_ALIAS_FLAG);
        logoCircle.setColor(accentColor);
        canvas.drawCircle(margin + 20, y + 10, 16, logoCircle);

        // Academy name & tagline
        Paint brandName = new Paint(textBold);
        brandName.setTextSize(18);
        canvas.drawText("SPORTS ACADEMY", margin + 50, y + 5, brandName);

        Paint brandTag = new Paint(text);
        brandTag.setColor(Color.parseColor("#6B7280"));
        brandTag.setTextSize(10);
        canvas.drawText("Professional Training & Excellence", margin + 50, y + 20, brandTag);

        // Right side: INVOICE label on subtle card
        int invoiceBoxRight = pageWidth - margin;
        int invoiceBoxLeft = invoiceBoxRight - 160;
        int invoiceBoxTop = y - 10;
        int invoiceBoxBottom = invoiceBoxTop + 65;

        Paint invoiceBoxBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        invoiceBoxBg.setColor(Color.WHITE);
        invoiceBoxBg.setStyle(Paint.Style.FILL);
        canvas.drawRect(invoiceBoxLeft, invoiceBoxTop, invoiceBoxRight, invoiceBoxBottom, invoiceBoxBg);

        Paint invoiceBoxBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        invoiceBoxBorder.setColor(borderColor);
        invoiceBoxBorder.setStyle(Paint.Style.STROKE);
        invoiceBoxBorder.setStrokeWidth(1);
        canvas.drawRect(invoiceBoxLeft, invoiceBoxTop, invoiceBoxRight, invoiceBoxBottom, invoiceBoxBorder);

        Paint invoiceTitle = new Paint(textBold);
        invoiceTitle.setTextSize(16);
        invoiceTitle.setTextAlign(Paint.Align.RIGHT);
        invoiceTitle.setColor(accentColor);
        canvas.drawText("INVOICE", invoiceBoxRight - 15, invoiceBoxTop + 22, invoiceTitle);

        Paint invoiceSubLabel = new Paint(label);
        invoiceSubLabel.setTextAlign(Paint.Align.RIGHT);
        invoiceSubLabel.setTextSize(9);

        Paint invoiceSubValue = new Paint(text);
        invoiceSubValue.setTextAlign(Paint.Align.RIGHT);
        invoiceSubValue.setTextSize(10);
        invoiceSubValue.setColor(Color.parseColor("#111827"));

        int metaY = invoiceBoxTop + 38;
        canvas.drawText("Date", invoiceBoxRight - 15, metaY, invoiceSubLabel);
        canvas.drawText(safe(payment.getDate()), invoiceBoxRight - 15, metaY + 11, invoiceSubValue);

        metaY += 24;
        canvas.drawText("Invoice No.", invoiceBoxRight - 15, metaY, invoiceSubLabel);
        canvas.drawText("#INV-" + safe(payment.getPaymentId()), invoiceBoxRight - 15, metaY + 11, invoiceSubValue);

        y = invoiceBoxBottom + 25;

        /* ========= DIVIDER ========= */
        canvas.drawLine(margin, y, pageWidth - margin, y, linePaint);
        y += 20;

        /* ========= BILL TO & INVOICE DETAILS ========= */
        int colGap = 40;
        int leftColX = margin;
        int rightColX = pageWidth / 2 + colGap;

        // Left: Billed to
        canvas.drawText("BILLED TO", leftColX, y, label);
        y += 14;
        Paint billToName = new Paint(textBold);
        billToName.setTextSize(13);
        canvas.drawText(studentName != null ? studentName : "Student Name", leftColX, y, billToName);

        y += 14;
        canvas.drawText(studentPhone != null ? "+91 " + studentPhone : "", leftColX, y, text);

        y += 18;
        // Optional extra: small student label line
        canvas.drawText("Student ID / Ref: " + safe(payment.getPaymentId()), leftColX, y, label);


        int rightMetaY = (int) (y - 34);
        canvas.drawText("INVOICE DETAILS", rightColX, rightMetaY, label);
        rightMetaY += 14;

        drawKeyValue(canvas, "Payment Date", safe(payment.getDate()), rightColX, rightMetaY, text, label);
        rightMetaY += 14;

        y += 25;

        /* ========= ITEM TABLE HEADER ========= */
        int tableLeft = margin;
        int tableRight = pageWidth - margin;
        int descColX = tableLeft + 12;
        int amountColX = tableRight - 12;

        // Header background
        canvas.drawRect(tableLeft, y, tableRight, y + 32, accent);
        Paint tableHeaderText = new Paint(textBold);
        tableHeaderText.setColor(Color.WHITE);
        tableHeaderText.setTextSize(11);

        canvas.drawText("DESCRIPTION", descColX, y + 21, tableHeaderText);
        tableHeaderText.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("AMOUNT (INR)", amountColX, y + 21, tableHeaderText);
        tableHeaderText.setTextAlign(Paint.Align.LEFT);

        y += 32;

        // Single item row (you can expand later)
        canvas.drawRect(tableLeft, y, tableRight, y + 34, lightBg);

        String description = safe(payment.getTitle(), "Academy Fee Payment");
        String amount = "₹ " + safe(payment.getAmount(), "0");

        // Left: description (wrap to second line if needed could be added later)
        canvas.drawText(description, descColX, y + 22, text);

        // Right: amount
        Paint amountText = new Paint(textBold);
        amountText.setTextSize(12);
        amountText.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(amount, amountColX, y + 22, amountText);
        amountText.setTextAlign(Paint.Align.LEFT);

        y += 38;

        // Thin line under row
        canvas.drawLine(tableLeft, y, tableRight, y, linePaint);

        /* ========= SUMMARY (SUBTOTAL / TOTAL) ========= */
        y += 12;

        int summaryLeft = tableRight - 220;
        int rowHeight = 20;

        // Subtotal row
        drawSummaryRow(canvas, "Subtotal", amount, summaryLeft, y, tableRight, text, textBold, label);
        y += rowHeight;

        // Discount row (if you want to show 0, looks professional)
        drawSummaryRow(canvas, "Discount", "₹ 0", summaryLeft, y, tableRight, text, textBold, label);
        y += rowHeight;

        // Grand total block
        y += 8;
        int totalBoxTop = y;
        int totalBoxBottom = y + 48;

        Paint totalBoxBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        totalBoxBg.setColor(Color.parseColor("#E0ECF8")); // Slightly stronger but still soft
        canvas.drawRect(summaryLeft, totalBoxTop, tableRight, totalBoxBottom, totalBoxBg);

        Paint totalLabel = new Paint(label);
        totalLabel.setTextSize(10);
        totalLabel.setColor(Color.parseColor("#1F2933"));

        canvas.drawText("Total Amount Due", summaryLeft + 12, totalBoxTop + 20, totalLabel);

        Paint totalValue = new Paint(textBold);
        totalValue.setTextSize(16);
        totalValue.setTextAlign(Paint.Align.RIGHT);
        totalValue.setColor(accentColor);
        canvas.drawText(amount, tableRight - 12, totalBoxTop + 30, totalValue);
        totalValue.setTextAlign(Paint.Align.LEFT);

        y = totalBoxBottom + 28;

        /* ========= PAYMENT INFO & STATUS ========= */
        // Payment method label refined
        canvas.drawText("PAYMENT INFO", margin, y, label);
        y += 14;

        Paint infoText = new Paint(text);
        infoText.setTextSize(10);
        infoText.setColor(Color.parseColor("#4B5563"));
        canvas.drawText("Method: " + safe(payment.getMethod(), "Online"), margin, y, infoText);
        y += 14;
        canvas.drawText("Reference: " + safe(payment.getPaymentId()), margin, y, infoText);

        // Status pill on right
        String status = safe(payment.getStatus(), "PAID");
        int statusRight = tableRight;
        int statusLeft = statusRight - 120;
        int statusTop = y - 24;
        int statusBottom = statusTop + 32;

        Paint statusBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        int statusColor = status.equalsIgnoreCase("PAID")
                ? Color.parseColor("#DCFCE7")
                : Color.parseColor("#FEF3C7");
        int statusTextColor = status.equalsIgnoreCase("PAID")
                ? Color.parseColor("#15803D")
                : Color.parseColor("#92400E");

        statusBg.setColor(statusColor);
        canvas.drawRoundRect(statusLeft, statusTop, statusRight, statusBottom, 50, 50, statusBg);

        Paint statusLabel = new Paint(label);
        statusLabel.setTextAlign(Paint.Align.CENTER);
        statusLabel.setColor(statusTextColor);
        statusLabel.setTextSize(9);
        canvas.drawText("STATUS", (statusLeft + statusRight) / 2f, statusTop + 12, statusLabel);

        Paint statusValue = new Paint(textBold);
        statusValue.setTextAlign(Paint.Align.CENTER);
        statusValue.setColor(statusTextColor);
        statusValue.setTextSize(11);
        canvas.drawText(status.toUpperCase(), (statusLeft + statusRight) / 2f, statusTop + 26, statusValue);

        y = statusBottom + 28;

        /* ========= NOTES / TERMS ========= */
        Paint noteTitle = new Paint(label);
        noteTitle.setTextSize(9);
        canvas.drawText("TERMS & NOTES", margin, y, noteTitle);

        y += 14;


        Paint noteText = new Paint(label);
        noteText.setColor(Color.parseColor("#6B7280"));
        noteText.setTextSize(9);
        canvas.drawText("Payment received in full for the above services.", margin, y, noteText);
        y += 12;
        canvas.drawText("Please retain this invoice for your records.", margin, y, noteText);

        /* ========= FOOTER ========= */
        Paint footer = new Paint(label);
        footer.setTextSize(8);
        footer.setTextAlign(Paint.Align.CENTER);
        footer.setColor(Color.parseColor("#9CA3AF"));

        canvas.drawLine(margin, pageHeight - 55, pageWidth - margin, pageHeight - 55, linePaint);
        canvas.drawText(
                "This is a system generated invoice and does not require a signature.",
                pageWidth / 2f,
                pageHeight - 38,
                footer
        );
        canvas.drawText(
                "For any queries, contact: support@sportsacademy.com | +91-XXXXXXXXXX",
                pageWidth / 2f,
                pageHeight - 24,
                footer
        );

        document.finishPage(page);
        savePdf(context, document, payment);
    }

    /* ========= HELPERS ========= */

    private static void drawKeyValue(Canvas canvas,
                                     String key,
                                     String value,
                                     int x,
                                     int y,
                                     Paint valuePaint,
                                     Paint keyPaint) {

        canvas.drawText(key, x, y, keyPaint);
        valuePaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(value, x, y + 13, valuePaint);
    }

    private static void drawSummaryRow(Canvas canvas,
                                       String label,
                                       String value,
                                       int left,
                                       int top,
                                       int right,
                                       Paint text,
                                       Paint bold,
                                       Paint labelPaint) {

        int baseline = top + 14;
        canvas.drawText(label, left + 12, baseline, labelPaint);

        Paint valuePaint = new Paint(bold);
        valuePaint.setTextAlign(Paint.Align.RIGHT);
        valuePaint.setTextSize(11);
        canvas.drawText(value, right - 12, baseline, valuePaint);
    }

    /* ========= SAVE PDF ========= */
    private static void savePdf(Context context, PdfDocument document, PaymentHistoryModel payment) {
        String fileName = "Invoice_" + System.currentTimeMillis() + ".pdf";

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/AcademyInvoices");

                Uri uri = context.getContentResolver()
                        .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

                if (uri != null) {
                    OutputStream os = context.getContentResolver().openOutputStream(uri);
                    document.writeTo(os);
                    os.close();
                    Toast.makeText(context, "Invoice saved successfully", Toast.LENGTH_LONG).show();
                    openPdf(context, uri);
                }
            } else {
                File file = new File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        fileName
                );
                document.writeTo(new FileOutputStream(file));
                Toast.makeText(context, "Invoice saved in Downloads", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        document.close();
    }

    private static void openPdf(Context context, Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "No PDF viewer found", Toast.LENGTH_SHORT).show();
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String safe(String value, String fallback) {
        return value == null ? fallback : value;
    }
}
