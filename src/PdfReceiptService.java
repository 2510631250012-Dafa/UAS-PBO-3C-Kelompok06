
package id.kickoff.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import id.kickoff.config.Koneksi;

import java.awt.Color;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PdfReceiptService {

    private static final Color GREEN = new Color(25, 120, 72);
    private static final Color DARK = new Color(20, 65, 48);
    private static final Color LIGHT = new Color(231, 245, 236);
    private static final Color BORDER = new Color(215, 230, 220);
    private static final Color GRAY = new Color(105, 115, 108);

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public PdfReceiptService() {
        rupiah.setMaximumFractionDigits(0);
        rupiah.setMinimumFractionDigits(0);
    }

    public void cetak(int id, String path) throws Exception {

        String q = "SELECT pm.id_pemesanan, pg.nama, pg.no_telepon, "
                + "l.nama_lapangan, pm.tanggal_booking, "
                + "pm.jam_mulai, pm.jam_selesai, pm.total_harga, "
                + "pm.status_booking, "
                + "COALESCE((SELECT SUM(pb.jumlah_bayar) "
                + "FROM pembayaran pb "
                + "WHERE pb.id_pemesanan=pm.id_pemesanan "
                + "AND pb.status_pembayaran='Berhasil'),0) AS dibayar "
                + "FROM pemesanan pm "
                + "JOIN pengguna pg ON pg.id_pengguna=pm.id_pengguna "
                + "JOIN lapangan l ON l.id_lapangan=pm.id_lapangan "
                + "WHERE pm.id_pemesanan=?";

        try (Connection c = Koneksi.getConnection();
             PreparedStatement p = c.prepareStatement(q)) {

            p.setInt(1, id);

            try (ResultSet r = p.executeQuery()) {

                if (!r.next()) {
                    throw new SQLException("Booking tidak ditemukan.");
                }

                BigDecimal total = r.getBigDecimal("total_harga");
                BigDecimal dibayar = r.getBigDecimal("dibayar");
                BigDecimal sisa = total.subtract(dibayar);

                Document d = new Document(
                        PageSize.A5, 32, 32, 30, 30
                );

                try {
                    PdfWriter.getInstance(
                            d, new FileOutputStream(path)
                    );

                    d.open();

                    Font logoFont = new Font(
                            Font.HELVETICA, 27, Font.BOLD, GREEN
                    );

                    Font subLogoFont = new Font(
                            Font.HELVETICA, 8, Font.BOLD, GREEN
                    );

                    Font titleFont = new Font(
                            Font.HELVETICA, 13, Font.BOLD, DARK
                    );

                    Font sectionFont = new Font(
                            Font.HELVETICA, 10, Font.BOLD, Color.WHITE
                    );

                    Font labelFont = new Font(
                            Font.HELVETICA, 9, Font.BOLD, DARK
                    );

                    Font valueFont = new Font(
                            Font.HELVETICA, 9, Font.NORMAL, Color.BLACK
                    );

                    Font totalFont = new Font(
                            Font.HELVETICA, 12, Font.BOLD, GREEN
                    );

                    Font footerFont = new Font(
                            Font.HELVETICA, 9, Font.ITALIC, DARK
                    );

                    Font smallFont = new Font(
                            Font.HELVETICA, 8, Font.NORMAL, GRAY
                    );

                    // HEADER KICKOFF
                    PdfPTable header = new PdfPTable(2);
                    header.setWidthPercentage(100);
                    header.setWidths(new float[]{1.15f, 1.4f});
                    header.setSpacingAfter(12);

                    PdfPCell brand = new PdfPCell();
                    brand.setBorder(Rectangle.NO_BORDER);
                    brand.addElement(new Paragraph("KICKOFF", logoFont));
                    brand.addElement(new Paragraph(
                            "BOOKING FUTSAL", subLogoFont
                    ));

                    PdfPCell receiptTitle = new PdfPCell();
                    receiptTitle.setBorder(Rectangle.NO_BORDER);
                    receiptTitle.setVerticalAlignment(
                            Element.ALIGN_MIDDLE
                    );
                    receiptTitle.setHorizontalAlignment(
                            Element.ALIGN_RIGHT
                    );
                    receiptTitle.addElement(new Paragraph(
                            "BUKTI PEMESANAN",
                            titleFont
                    ));
                    receiptTitle.addElement(new Paragraph(
                            "& PEMBAYARAN", titleFont
                    ));

                    header.addCell(brand);
                    header.addCell(receiptTitle);

                    d.add(header);

                    // GARIS HIJAU
                    PdfPTable line = new PdfPTable(1);
                    line.setWidthPercentage(100);

                    PdfPCell lineCell = new PdfPCell();
                    lineCell.setBackgroundColor(GREEN);
                    lineCell.setFixedHeight(5);
                    lineCell.setBorder(Rectangle.NO_BORDER);

                    line.addCell(lineCell);
                    line.setSpacingAfter(12);
                    d.add(line);

                    // ID BOOKING DAN TANGGAL CETAK
                    PdfPTable identity = new PdfPTable(2);
                    identity.setWidthPercentage(100);
                    identity.setWidths(new float[]{1, 1});
                    identity.setSpacingAfter(14);

                    PdfPCell idCell = new PdfPCell();
                    idCell.setBackgroundColor(LIGHT);
                    idCell.setBorderColor(LIGHT);
                    idCell.setPadding(10);
                    idCell.addElement(new Paragraph(
                            "ID BOOKING", labelFont
                    ));
                    idCell.addElement(new Paragraph(
                            String.valueOf(r.getInt("id_pemesanan")),
                            new Font(Font.HELVETICA, 17,
                                    Font.BOLD, GREEN)
                    ));

                    PdfPCell dateCell = new PdfPCell();
                    dateCell.setBackgroundColor(LIGHT);
                    dateCell.setBorderColor(LIGHT);
                    dateCell.setPadding(10);
                    dateCell.setHorizontalAlignment(
                            Element.ALIGN_RIGHT
                    );
                    dateCell.addElement(new Paragraph(
                            "TANGGAL CETAK", labelFont
                    ));
                    dateCell.addElement(new Paragraph(
                            new SimpleDateFormat(
                                    "dd/MM/yyyy HH:mm"
                            ).format(new Date()),
                            valueFont
                    ));

                    identity.addCell(idCell);
                    identity.addCell(dateCell);
                    d.add(identity);

                    // INFORMASI PELANGGAN
                    tambahSection(d, "INFORMASI PELANGGAN",
                            sectionFont);

                    PdfPTable customer = buatTabel();

                    tambahBaris(customer, "Nama Pelanggan",
                            r.getString("nama"), labelFont, valueFont);

                    tambahBaris(customer, "No. HP",
                            r.getString("no_telepon"),
                            labelFont, valueFont);

                    d.add(customer);

                    // DETAIL BOOKING
                    tambahSection(d, "DETAIL BOOKING",
                            sectionFont);

                    PdfPTable booking = buatTabel();

                    tambahBaris(booking, "Lapangan",
                            r.getString("nama_lapangan"),
                            labelFont, valueFont);

                    tambahBaris(booking, "Tanggal",
                            r.getDate("tanggal_booking").toString(),
                            labelFont, valueFont);

                    tambahBaris(booking, "Jam",
                            r.getTime("jam_mulai") + " - "
                            + r.getTime("jam_selesai"),
                            labelFont, valueFont);

                    tambahBaris(booking, "Total Biaya",
                            rupiah.format(total),
                            labelFont, totalFont);

                    d.add(booking);

                    // RINGKASAN PEMBAYARAN
                    tambahSection(d, "RINGKASAN PEMBAYARAN",
                            sectionFont);

                    PdfPTable payment = buatTabel();

                    tambahBaris(payment, "Sudah Dibayar",
                            rupiah.format(dibayar),
                            labelFont, valueFont);

                    PdfPCell sisaLabel = new PdfPCell(
                            new Phrase("Sisa Tagihan", labelFont)
                    );

                    PdfPCell sisaValue = new PdfPCell(
                            new Phrase(rupiah.format(sisa), totalFont)
                    );

                    sisaLabel.setBackgroundColor(LIGHT);
                    sisaValue.setBackgroundColor(LIGHT);

                    aturCell(sisaLabel);
                    aturCell(sisaValue);

                    payment.addCell(sisaLabel);
                    payment.addCell(sisaValue);

                    d.add(payment);

                    // STATUS BOOKING
                    PdfPTable statusTable = new PdfPTable(1);
                    statusTable.setWidthPercentage(100);
                    statusTable.setSpacingBefore(12);
                    statusTable.setSpacingAfter(15);

                    String status = r.getString("status_booking");

                    Color statusColor = "Dibatalkan".equalsIgnoreCase(status)
                            ? new Color(170, 55, 55) : GREEN;

                    PdfPCell statusCell = new PdfPCell(
                            new Phrase(
                                    "STATUS BOOKING: " + status,
                                    new Font(Font.HELVETICA, 11,
                                            Font.BOLD, statusColor)
                            )
                    );

                    statusCell.setBackgroundColor(LIGHT);
                    statusCell.setHorizontalAlignment(
                            Element.ALIGN_CENTER
                    );
                    statusCell.setPadding(11);
                    statusCell.setBorderColor(LIGHT);

                    statusTable.addCell(statusCell);
                    d.add(statusTable);

                    // FOOTER
                    Paragraph thanks = new Paragraph(
                            "Terima kasih telah menggunakan KICKOFF!",
                            footerFont
                    );

                    thanks.setAlignment(Element.ALIGN_CENTER);
                    thanks.setSpacingBefore(5);
                    thanks.setSpacingAfter(5);
                    d.add(thanks);

                    Paragraph note = new Paragraph(
                            "Simpan bukti ini sebagai referensi "
                            + "pemesanan dan pembayaran Anda.",
                            smallFont
                    );

                    note.setAlignment(Element.ALIGN_CENTER);
                    d.add(note);

                } finally {
                    if (d.isOpen()) {
                        d.close();
                    }
                }
            }
        }
    }

    private PdfPTable buatTabel() throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{1.15f, 2f});
        table.setSpacingAfter(8);
        return table;
    }

    private void tambahSection(
            Document d, String judul, Font font
    ) throws DocumentException {

        PdfPTable section = new PdfPTable(1);
        section.setWidthPercentage(100);
        section.setSpacingBefore(5);
        section.setSpacingAfter(5);

        PdfPCell cell = new PdfPCell(
                new Phrase(judul, font)
        );

        cell.setBackgroundColor(GREEN);
        cell.setBorderColor(GREEN);
        cell.setPadding(8);

        section.addCell(cell);
        d.add(section);
    }

    private void tambahBaris(
            PdfPTable table,
            String label,
            String value,
            Font labelFont,
            Font valueFont
    ) {

        PdfPCell left = new PdfPCell(
                new Phrase(label, labelFont)
        );

        PdfPCell right = new PdfPCell(
                new Phrase(value == null ? "-" : value, valueFont)
        );

        left.setBackgroundColor(LIGHT);
        right.setBackgroundColor(Color.WHITE);

        aturCell(left);
        aturCell(right);

        table.addCell(left);
        table.addCell(right);
    }

    private void aturCell(PdfPCell cell) {
        cell.setPadding(8);
        cell.setBorderColor(BORDER);
        cell.setBorderWidth(0.7f);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
    }
}