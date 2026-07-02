package com.megasupply.pos_backend.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.megasupply.pos_backend.dto.OrdersDTO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Service responsible for generating dynamic, professional PDF reports.
 * Utilizes the OpenPDF library to construct tabular sales and profit summaries.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Service
public class PdfReportService {

    /**
     * Constructs and streams a PDF document directly to the HTTP response.
     *
     * @param response The HTTP servlet response to stream the file.
     * @param ordersList The historical list of transactions to be reported.
     * @throws IOException If streaming fails.
     */
    public void exportSalesAndProfitReport(HttpServletResponse response, List<OrdersDTO> ordersList) throws IOException {
        // 1. Initialize Document (A4 Size)
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        // 2. Define Fonts
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        titleFont.setSize(18);
        titleFont.setColor(new Color(0, 91, 150)); // Corporate Blue

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        headerFont.setColor(Color.WHITE);

        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA);
        dataFont.setSize(10);

        // 3. Add Document Title & Subtitle
        Paragraph title = new Paragraph("Mega Supply POS - Sales & Profit Report", titleFont);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date()));
        subtitle.setAlignment(Paragraph.ALIGN_CENTER);
        subtitle.setSpacingAfter(20);
        document.add(subtitle);

        // 4. Create Data Table (5 Columns)
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100f);
        table.setWidths(new float[]{1.5f, 3.0f, 2.5f, 2.5f, 2.0f});

        // 5. Build Table Headers
        String[] headers = {"Order ID", "Date & Time", "Payment Mode", "Net Total (Rs.)", "Profit (Rs.)"};
        for (String headerTitle : headers) {
            PdfPCell headerCell = new PdfPCell();
            headerCell.setBackgroundColor(Color.DARK_GRAY);
            headerCell.setPadding(8);
            headerCell.setPhrase(new Phrase(headerTitle, headerFont));
            table.addCell(headerCell);
        }

        // 6. Populate Table Rows and Accumulate Totals
        double aggregateTotal = 0;
        double aggregateProfit = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        for (OrdersDTO order : ordersList) {
            table.addCell(new Phrase("ORD-" + order.getOrderId(), dataFont));
            table.addCell(new Phrase(sdf.format(order.getOrderDate()), dataFont));
            table.addCell(new Phrase(order.getPaymentMethod() != null ? order.getPaymentMethod() : "CASH", dataFont));
            table.addCell(new Phrase(String.format("%.2f", order.getTotalAmount()), dataFont));

            // Handle null profits safely
            double orderProfit = order.getTotalProfit() != null ? order.getTotalProfit() : 0.0;
            table.addCell(new Phrase(String.format("%.2f", orderProfit), dataFont));

            aggregateTotal += order.getTotalAmount();
            aggregateProfit += orderProfit;
        }
        document.add(table);

        // 7. Add Final Grand Totals at the bottom
        Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        totalFont.setSize(12);
        totalFont.setColor(Color.RED);

        Paragraph grandTotals = new Paragraph(
                "\nGrand Net Total: Rs. " + String.format("%.2f", aggregateTotal) +
                        "\nGrand Total Profit: Rs. " + String.format("%.2f", aggregateProfit),
                totalFont
        );
        grandTotals.setAlignment(Paragraph.ALIGN_RIGHT);
        document.add(grandTotals);

        // 8. Finalize Document
        document.close();
    }
}