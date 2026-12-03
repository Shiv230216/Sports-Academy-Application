package com.spark.sportsacademy.Helper;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TCFormGenerator {

    public static void generateTCForm(Context context,
                                      String studentName,
                                      String parentName,
                                      String studentPhone,
                                      Bitmap signatureBitmap) {

        int pageWidth = 595;   // A4 width
        int pageHeight = 842;  // A4 height
        int margin = 50;

        PdfDocument document = new PdfDocument();
        PdfDocument.Page page = document.startPage(
                new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        );

        Canvas canvas = page.getCanvas();

        // Paints
        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.parseColor("#04447E"));
        titlePaint.setTextSize(22);
        titlePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        Paint headerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        headerPaint.setColor(Color.BLACK);
        headerPaint.setTextSize(14);
        headerPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        Paint bodyBoldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyBoldPaint.setColor(Color.BLACK);
        bodyBoldPaint.setTextSize(12);
        bodyBoldPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.parseColor("#333333"));
        bodyPaint.setTextSize(12);
        bodyPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
        
        Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.GRAY);
        labelPaint.setTextSize(10);

        int y = margin + 20;

        // Title
        canvas.drawText("TERMS & CONDITIONS AGREEMENT", margin, y, titlePaint);
        y += 40;

        // Branding
        canvas.drawText("Sports Academy", margin, y, headerPaint);
        y += 20;
        
        String date = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
        canvas.drawText("Date: " + date, margin, y, bodyPaint);
        y += 40;

        // Student Info Block
        canvas.drawRect(margin, y, pageWidth - margin, y + 60, getLightBgPaint());
        int infoY = y + 25;
        canvas.drawText("STUDENT NAME", margin + 15, infoY, labelPaint);
        canvas.drawText(studentName != null ? studentName : "N/A", margin + 15, infoY + 18, bodyPaint);
        
        canvas.drawText("STUDENT PHONE", pageWidth / 2 + 15, infoY, labelPaint);
        canvas.drawText("+91 " + studentPhone, pageWidth / 2 + 15, infoY + 18, bodyPaint);
        y += 80;

        // Agreement Text
        canvas.drawText("Agreed Terms:", margin, y, headerPaint);
        y += 25;

        // Structure: Header | Content
        String[][] termsData = {
            {"1. Payment Terms:", " The coaching fee is non-refundable and must be paid in full."},
            {"2. Code of Conduct:", " Players must behave respectfully. Misbehavior leads to action."},
            {"3. Injury/Illness:", " Academy is not responsible for injuries sustained during training."},
            {"4. Transit:", " Parents are responsible for safe transportation to and from the academy."},
            {"5. Media:", " I authorize the academy to use photos/videos for promotional purposes."}
        };

        for (String[] term : termsData) {
            y = drawMixedText(canvas, term[0], term[1], margin, y, pageWidth - (margin * 2), bodyBoldPaint, bodyPaint);
            y += 10;
        }

        y += 40;

        // Signature Section
        canvas.drawText("PARENT SIGNATURE", margin, y, headerPaint);
        y += 15;
        
        if (signatureBitmap != null) {
            Paint boxPaint = new Paint();
            boxPaint.setStyle(Paint.Style.STROKE);
            boxPaint.setColor(Color.LTGRAY);
            canvas.drawRect(margin, y, margin + 200, y + 100, boxPaint);
            
            Bitmap scaledSign = Bitmap.createScaledBitmap(signatureBitmap, 180, 80, true);
            canvas.drawBitmap(scaledSign, margin + 10, y + 10, null);
            y += 110;
        } else {
            canvas.drawText("[No signature recorded]", margin, y + 15, bodyPaint);
            y += 30;
        }

        canvas.drawText("Signed by Parent: " + (parentName != null ? parentName : "N/A"), margin, y, bodyPaint);
        y += 15;
        canvas.drawText("Certified via Academy App digital enrollment system.", margin, y, labelPaint);

        canvas.drawText("This is an official document generated by Sports Academy.", pageWidth/2f, pageHeight - 40, getFooterPaint());

        document.finishPage(page);
        savePdf(context, document, studentName != null ? studentName : "Student");
    }

    private static int drawMixedText(Canvas canvas, String boldPart, String normalPart, int x, int y, int width, Paint boldPaint, Paint normalPaint) {
        float boldWidth = boldPaint.measureText(boldPart);
        canvas.drawText(boldPart, x, y, boldPaint);
        
        // Wrap the normal part starting after the bold part
        int currentX = x + (int)boldWidth;
        int remainingWidth = width - (int)boldWidth;
        
        String[] words = normalPart.trim().split(" ");
        StringBuilder line = new StringBuilder();
        boolean firstLine = true;

        for (String word : words) {
            int targetWidth = firstLine ? remainingWidth : width;
            if (normalPaint.measureText(line.toString() + word) < targetWidth) {
                line.append(word).append(" ");
            } else {
                canvas.drawText(line.toString(), firstLine ? currentX : x, y, normalPaint);
                y += normalPaint.getTextSize() * 1.5;
                line = new StringBuilder(word).append(" ");
                firstLine = false;
            }
        }
        canvas.drawText(line.toString(), firstLine ? currentX : x, y, normalPaint);
        return y + (int)(normalPaint.getTextSize() * 1.5);
    }

    private static int drawWrappedText(Canvas canvas, String text, int x, int y, int width, Paint paint) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            if (paint.measureText(line.toString() + word) < width) {
                line.append(word).append(" ");
            } else {
                canvas.drawText(line.toString(), x, y, paint);
                y += paint.getTextSize() * 1.5;
                line = new StringBuilder(word).append(" ");
            }
        }
        canvas.drawText(line.toString(), x, y, paint);
        return y + (int)(paint.getTextSize() * 1.5);
    }

    private static Paint getLightBgPaint() {
        Paint p = new Paint();
        p.setColor(Color.parseColor("#F1F5F9"));
        p.setStyle(Paint.Style.FILL);
        return p;
    }

    private static Paint getFooterPaint() {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.GRAY);
        p.setTextSize(9);
        p.setTextAlign(Paint.Align.CENTER);
        return p;
    }

    private static void savePdf(Context context, PdfDocument document, String name) {
        String fileName = "Signed_TC_" + name.replace(" ", "_").replace("/", "_") + "_" + System.currentTimeMillis() + ".pdf";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/AcademyForms");

                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream os = context.getContentResolver().openOutputStream(uri);
                    document.writeTo(os);
                    os.close();
                    showSuccessDialog(context);
                    openPdf(context, uri);
                }
            } else {
                File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName);
                document.writeTo(new FileOutputStream(file));
                showSuccessDialog(context);
                openPdf(context, Uri.fromFile(file));
            }
        } catch (Exception e) {
            Toast.makeText(context, "Download Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        } finally {
            document.close();
        }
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

    private static void showSuccessDialog(Context context) {
        try {
            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(context)
                    .setTitle("Success")
                    .setMessage("✅ Download Successfully")
                    .setCancelable(false)
                    .create();
            dialog.show();

            // Dismiss after 2 seconds
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            }, 2000);
        } catch (Exception e) {
            Toast.makeText(context, "Download Successfully", Toast.LENGTH_SHORT).show();
        }
    }
}
