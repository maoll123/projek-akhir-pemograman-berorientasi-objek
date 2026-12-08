package com.nusantaracargo.ui;

import com.nusantaracargo.exception.InvalidShipmentException;
import com.nusantaracargo.exception.OvercapacityException;
import com.nusantaracargo.exception.RouteMismatchException;
import com.nusantaracargo.exception.SpoilageRiskException;
import com.nusantaracargo.model.*;
import com.nusantaracargo.repository.ManifestRepository;
import com.nusantaracargo.repository.ShipmentRepository;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Nusantara Cargo - JavaFX Desktop GUI Application
 * Mengimplementasikan seluruh pilar OOP (Encapsulation, Inheritance,
 * Polymorphism, Composition, Aggregation, Custom Exception, File I/O).
 */
public class CargoJavaFxApp extends Application {
    private static final String CSV_PATH = "data/shipments.csv";
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    private ShipmentRepository shipmentRepo;
    private ManifestRepository manifestRepo;

    // Observable Lists untuk Binding JavaFX UI
    private ObservableList<Shipment> observableShipments;
    private ObservableList<DeliveryManifest> observableManifests;
    private ObservableList<Courier> observableCouriers;

    // UI Components Header & KPI
    private Label lblStorageBadge;
    private Label lblKpiShipments;
    private Label lblKpiWeight;
    private Label lblKpiRevenue;
    private Label lblKpiManifests;

    // UI Components Form Pengiriman
    private ComboBox<String> cmbShipmentType;
    private TextField txtTrackingNo;
    private ComboBox<String> cmbDestCity;
    private TextField txtCustName;
    private TextField txtCustPhone;
    private TextField txtReceiverName;
    private TextField txtReceiverAddr;
    private TextField txtActualWeight;
    private TextField txtBaseRate;
    private TextField txtTransitHours;

    // Dynamic Form Sections
    private GridPane gridVolumeFields;
    private TextField txtLength;
    private TextField txtWidth;
    private TextField txtHeight;
    private TextField txtPalletFee;

    private GridPane gridColdFields;
    private TextField txtTargetTemp;
    private TextField txtCoolingSurcharge;

    private Label lblPreviewChargeable;
    private Label lblPreviewCost;

    // UI Components Manifest
    private ComboBox<DeliveryManifest> cmbManifest;
    private Label lblManifestRegion;
    private Label lblCourierName;
    private Label lblCourierPlate;
    private Label lblManifestLoadRatio;
    private ProgressBar pbManifestCapacity;
    private ComboBox<Shipment> cmbShipmentToAssign;
    private CheckBox chkPriorityRoute;
    private VBox vBoxManifestItems;

    // UI Components TableView
    private TableView<Shipment> tableShipments;
    private FilteredList<Shipment> filteredShipments;
    private TextField txtSearchTable;
    private ComboBox<String> cmbRegionFilter;

    @Override
    public void init() {
        shipmentRepo = new ShipmentRepository();
        manifestRepo = new ManifestRepository();

        // Inisialisasi data dari berkas CSV jika ada, atau generate data simulasi
        File csvFile = new File(CSV_PATH);
        if (csvFile.exists()) {
            try {
                int count = shipmentRepo.loadFromFile(CSV_PATH);
                if (count == 0) {
                    shipmentRepo.initializeDefaultData();
                }
            } catch (Exception e) {
                shipmentRepo.initializeDefaultData();
            }
        } else {
            shipmentRepo.initializeDefaultData();
        }

        observableShipments = FXCollections.observableArrayList(shipmentRepo.getAllShipments());
        observableManifests = FXCollections.observableArrayList(manifestRepo.getAllManifests());
        observableCouriers = FXCollections.observableArrayList(manifestRepo.getAllCouriers());
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Nusantara Cargo & Cold-Chain Logistics Management System");

        // BorderPane sebagai root layout utama
        BorderPane root = new BorderPane();

        // 1. Fixed Top Section: Header Bar
        root.setTop(createHeaderBar(primaryStage));

        // 2. Main Content inside ONE comprehensive ScrollPane
        VBox contentBox = new VBox(12);
        contentBox.setPadding(new Insets(12, 16, 24, 16));

        // A. KPI Cards
        HBox kpiCards = createKpiSummaryCards();

        // B. Left Form & Right Manifest (HBox)
        HBox centerForms = new HBox(14);
        VBox leftFormPanel = createShipmentFormPanel();
        VBox rightManifestPanel = createManifestPanel();
        HBox.setHgrow(leftFormPanel, Priority.ALWAYS);
        HBox.setHgrow(rightManifestPanel, Priority.ALWAYS);
        leftFormPanel.setPrefWidth(550);
        rightManifestPanel.setPrefWidth(450);
        centerForms.getChildren().addAll(leftFormPanel, rightManifestPanel);

        // C. Table Database Panel (Bottom)
        VBox tablePanel = createTablePanel();

        contentBox.getChildren().addAll(kpiCards, centerForms, tablePanel);

        // Bungkus contentBox ke dalam Main ScrollPane agar seluruh layar dapat di-scroll dengan mulus
        ScrollPane mainScrollPane = new ScrollPane(contentBox);
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        mainScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");

        root.setCenter(mainScrollPane);

        // Setup Scene & CSS Styling
        Scene scene = new Scene(root, 1280, 840);
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception ignored) {}

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(680);

        // Pasang Event Handler Konfirmasi Keluar saat ada perubahan yang belum disimpan
        primaryStage.setOnCloseRequest(e -> {
            if (shipmentRepo.hasUnsavedChanges()) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Konfirmasi Keluar Aplikasi");
                alert.setHeaderText("Terdapat perubahan data yang BELUM DISIMPAN ke file CSV!");
                alert.setContentText("Apakah Anda ingin menyimpan seluruh data kargo sebelum keluar?");

                ButtonType btnSaveExit = new ButtonType("Simpan & Keluar");
                ButtonType btnExitNoSave = new ButtonType("Keluar Tanpa Simpan");
                ButtonType btnCancel = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);

                alert.getButtonTypes().setAll(btnSaveExit, btnExitNoSave, btnCancel);
                Optional<ButtonType> result = alert.showAndWait();

                if (result.isPresent()) {
                    if (result.get() == btnSaveExit) {
                        saveToCsv();
                    } else if (result.get() == btnCancel) {
                        e.consume(); // Batalkan penutupan jendela
                    }
                }
            }
        });

        // Update tampilan awal
        updateKpiCards();
        updateStorageBadge();
        updateManifestSelection();

        primaryStage.show();
    }

    // Helper untuk membuat label dengan kontras warna gelap tajam
    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("field-label");
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        return lbl;
    }

    // ==========================================
    // 1. TOP HEADER & STATUS BAR
    // ==========================================
    private HBox createHeaderBar(Stage stage) {
        HBox header = new HBox(16);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        // Title & Logo
        VBox titleBox = new VBox(2);
        Label lblTitle = new Label("NUSANTARA CARGO LOGISTICS");
        lblTitle.getStyleClass().add("header-title");
        Label lblSub = new Label("Sistem Ekspedisi Kargo Antarpulau & Rantai Pendingin (JavaFX Desktop Edition)");
        lblSub.getStyleClass().add("header-subtitle");
        titleBox.getChildren().addAll(lblTitle, lblSub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Storage Status Badge
        lblStorageBadge = new Label("Tersimpan di CSV");
        lblStorageBadge.getStyleClass().add("badge-saved");

        // Action Buttons
        Button btnReport = new Button("Laporan Omzet & Volume");
        btnReport.getStyleClass().add("btn-warning");
        btnReport.setOnAction(e -> showReportDialog(stage));

        Button btnSave = new Button("Simpan ke CSV");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setOnAction(e -> saveToCsv());

        Button btnLoad = new Button("Muat Ulang CSV");
        btnLoad.getStyleClass().add("btn-secondary");
        btnLoad.setOnAction(e -> loadFromCsv());

        header.getChildren().addAll(titleBox, spacer, lblStorageBadge, btnReport, btnSave, btnLoad);
        return header;
    }

    // ==========================================
    // 2. KPI SUMMARY CARDS
    // ==========================================
    private HBox createKpiSummaryCards() {
        HBox kpiContainer = new HBox(12);

        // Card 1: Total Kargo
        lblKpiShipments = new Label("0");
        lblKpiShipments.getStyleClass().add("kpi-value");
        VBox card1 = buildKpiCard("TOTAL KARGO AKTIF", lblKpiShipments, "Tercatat di Collection Memory");

        // Card 2: Total Beban Tertagih
        lblKpiWeight = new Label("0.0 kg");
        lblKpiWeight.getStyleClass().add("kpi-value");
        VBox card2 = buildKpiCard("BEBAN TERTAGIH (CHARGEABLE)", lblKpiWeight, "Polimorfik (Aktual vs Volumetrik)");

        // Card 3: Estimasi Omzet
        lblKpiRevenue = new Label("Rp 0");
        lblKpiRevenue.getStyleClass().add("kpi-value");
        lblKpiRevenue.setStyle("-fx-text-fill: #059669;");
        VBox card3 = buildKpiCard("ESTIMASI TOTAL OMZET", lblKpiRevenue, "Dynamic Binding calculateTotalCost()");

        // Card 4: Armada Kurir
        lblKpiManifests = new Label("0 Manifest");
        lblKpiManifests.getStyleClass().add("kpi-value");
        lblKpiManifests.setStyle("-fx-text-fill: #d97706;");
        VBox card4 = buildKpiCard("ARMADA KURIR TERDAFTAR", lblKpiManifests, "Validasi Overcapacity Aktif");

        HBox.setHgrow(card1, Priority.ALWAYS);
        HBox.setHgrow(card2, Priority.ALWAYS);
        HBox.setHgrow(card3, Priority.ALWAYS);
        HBox.setHgrow(card4, Priority.ALWAYS);

        kpiContainer.getChildren().addAll(card1, card2, card3, card4);
        return kpiContainer;
    }

    private VBox buildKpiCard(String title, Label valLabel, String sub) {
        VBox card = new VBox(3);
        card.getStyleClass().add("kpi-card");
        Label lblT = new Label(title);
        lblT.getStyleClass().add("kpi-title");
        lblT.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #475569;");
        Label lblS = new Label(sub);
        lblS.getStyleClass().add("kpi-subtitle");
        lblS.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
        card.getChildren().addAll(lblT, valLabel, lblS);
        return card;
    }

    // ==========================================
    // 3. LEFT PANEL: FORM PENDAFTARAN KARGO
    // ==========================================
    private VBox createShipmentFormPanel() {
        VBox panel = new VBox(8);
        panel.getStyleClass().add("panel-card");
        panel.setPadding(new Insets(12, 14, 12, 14));

        Label lblHeader = new Label("Pendaftaran Pengiriman Kargo Baru");
        lblHeader.getStyleClass().add("panel-header");
        lblHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lblDesc = new Label("Menerapkan Polimorfisme Inheritance (Shipment -> Regular / Volume / ColdChain)");
        lblDesc.getStyleClass().add("panel-description");
        lblDesc.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");

        // Service Type Selector
        Label lblType = createFieldLabel("Pilih Tipe Layanan Kargo:");

        cmbShipmentType = new ComboBox<>(FXCollections.observableArrayList("Regular Cargo", "Cargo Volume", "Cold-Chain"));
        cmbShipmentType.setValue("Regular Cargo");
        cmbShipmentType.setMaxWidth(Double.MAX_VALUE);
        cmbShipmentType.setOnAction(e -> toggleDynamicFormFields());

        // Standard Fields
        GridPane gridStandard = new GridPane();
        gridStandard.setHgap(8);
        gridStandard.setVgap(5);

        txtTrackingNo = new TextField();
        txtTrackingNo.setPromptText("Contoh: NCG-1005");
        cmbDestCity = new ComboBox<>(FXCollections.observableArrayList("Surabaya", "Gresik", "Sidoarjo", "Malang", "Jakarta", "Denpasar"));
        cmbDestCity.setEditable(true);
        cmbDestCity.setValue("Surabaya");
        cmbDestCity.setMaxWidth(Double.MAX_VALUE);

        gridStandard.add(createFieldLabel("Nomor Resi Unik:"), 0, 0);
        gridStandard.add(txtTrackingNo, 0, 1);
        gridStandard.add(createFieldLabel("Kota Tujuan:"), 1, 0);
        gridStandard.add(cmbDestCity, 1, 1);

        txtCustName = new TextField();
        txtCustName.setPromptText("Nama Pengirim");
        txtCustPhone = new TextField();
        txtCustPhone.setPromptText("No. Telepon");
        txtReceiverName = new TextField();
        txtReceiverName.setPromptText("Nama Penerima Kargo");
        txtReceiverAddr = new TextField();
        txtReceiverAddr.setPromptText("Contoh: Jl. Ahmad Yani No. 45, Surabaya");

        gridStandard.add(createFieldLabel("Identitas Pengirim:"), 0, 2);
        gridStandard.add(txtCustName, 0, 3);
        gridStandard.add(createFieldLabel("Telepon Pengirim:"), 1, 2);
        gridStandard.add(txtCustPhone, 1, 3);

        gridStandard.add(createFieldLabel("Nama Penerima:"), 0, 4);
        gridStandard.add(txtReceiverName, 0, 5);
        gridStandard.add(createFieldLabel("Alamat Lengkap Penerima:"), 1, 4);
        gridStandard.add(txtReceiverAddr, 1, 5);

        txtActualWeight = new TextField("5.0");
        txtBaseRate = new TextField("15000");
        txtTransitHours = new TextField("12");

        gridStandard.add(createFieldLabel("Berat Fisik (Kg):"), 0, 6);
        gridStandard.add(txtActualWeight, 0, 7);
        gridStandard.add(createFieldLabel("Tarif Dasar / Kg (Rp):"), 1, 6);
        gridStandard.add(txtBaseRate, 1, 7);

        gridStandard.add(createFieldLabel("Estimasi Transit (Jam):"), 0, 8);
        gridStandard.add(txtTransitHours, 0, 9);

        // Dynamic Section: Cargo Volume
        gridVolumeFields = new GridPane();
        gridVolumeFields.setHgap(8);
        gridVolumeFields.setVgap(4);
        gridVolumeFields.setPadding(new Insets(6, 8, 6, 8));
        gridVolumeFields.setStyle("-fx-background-color: #faf5ff; -fx-border-color: #d8b4fe; -fx-background-radius: 8px; -fx-border-radius: 8px;");

        txtLength = new TextField("50");
        txtWidth = new TextField("40");
        txtHeight = new TextField("30");
        txtPalletFee = new TextField("25000");

        gridVolumeFields.add(createFieldLabel("Panjang (cm):"), 0, 0);
        gridVolumeFields.add(txtLength, 0, 1);
        gridVolumeFields.add(createFieldLabel("Lebar (cm):"), 1, 0);
        gridVolumeFields.add(txtWidth, 1, 1);
        gridVolumeFields.add(createFieldLabel("Tinggi (cm):"), 2, 0);
        gridVolumeFields.add(txtHeight, 2, 1);
        gridVolumeFields.add(createFieldLabel("Biaya Handling Pallet (Rp):"), 0, 2);
        gridVolumeFields.add(txtPalletFee, 1, 2, 2, 1);

        // Dynamic Section: Cold-Chain
        gridColdFields = new GridPane();
        gridColdFields.setHgap(8);
        gridColdFields.setVgap(4);
        gridColdFields.setPadding(new Insets(6, 8, 6, 8));
        gridColdFields.setStyle("-fx-background-color: #f0fdfa; -fx-border-color: #5eead4; -fx-background-radius: 8px; -fx-border-radius: 8px;");

        txtTargetTemp = new TextField("4.0");
        txtCoolingSurcharge = new TextField("5000");

        gridColdFields.add(createFieldLabel("Suhu Target Termo (-25 s/d 8 °C):"), 0, 0);
        gridColdFields.add(txtTargetTemp, 0, 1);
        gridColdFields.add(createFieldLabel("Surcharge Pendingin / Kg (Rp):"), 1, 0);
        gridColdFields.add(txtCoolingSurcharge, 1, 1);

        // Live Preview Box
        HBox liveBox = new HBox(16);
        liveBox.setPadding(new Insets(8, 12, 8, 12));
        liveBox.setStyle("-fx-background-color: #0f172a; -fx-background-radius: 8px;");
        liveBox.setAlignment(Pos.CENTER_LEFT);

        VBox boxChargeable = new VBox(2);
        Label lblChargeTitle = new Label("BERAT TERTAGIH");
        lblChargeTitle.setStyle("-fx-font-size: 9px; -fx-text-fill: #94a3b8; -fx-font-weight: bold;");
        lblPreviewChargeable = new Label("5.0 kg");
        lblPreviewChargeable.setStyle("-fx-font-size: 14px; -fx-text-fill: #34d399; -fx-font-weight: bold;");
        boxChargeable.getChildren().addAll(lblChargeTitle, lblPreviewChargeable);

        Region previewSpacer = new Region();
        HBox.setHgrow(previewSpacer, Priority.ALWAYS);

        VBox boxCost = new VBox(2);
        boxCost.setAlignment(Pos.CENTER_RIGHT);
        Label lblCostTitle = new Label("ESTIMASI BIAYA");
        lblCostTitle.setStyle("-fx-font-size: 9px; -fx-text-fill: #94a3b8; -fx-font-weight: bold;");
        lblPreviewCost = new Label("Rp 75.000");
        lblPreviewCost.setStyle("-fx-font-size: 15px; -fx-text-fill: #34d399; -fx-font-weight: bold;");
        boxCost.getChildren().addAll(lblCostTitle, lblPreviewCost);

        liveBox.getChildren().addAll(boxChargeable, previewSpacer, boxCost);

        // Listener untuk Auto Live Calculation
        Runnable calcListener = this::updateLiveCalculation;
        txtActualWeight.textProperty().addListener((o, oldV, newV) -> calcListener.run());
        txtBaseRate.textProperty().addListener((o, oldV, newV) -> calcListener.run());
        txtLength.textProperty().addListener((o, oldV, newV) -> calcListener.run());
        txtWidth.textProperty().addListener((o, oldV, newV) -> calcListener.run());
        txtHeight.textProperty().addListener((o, oldV, newV) -> calcListener.run());
        txtPalletFee.textProperty().addListener((o, oldV, newV) -> calcListener.run());
        txtCoolingSurcharge.textProperty().addListener((o, oldV, newV) -> calcListener.run());

        Button btnSubmit = new Button("Daftarkan Kargo ke Sistem");
        btnSubmit.getStyleClass().add("btn-primary");
        btnSubmit.setMaxWidth(Double.MAX_VALUE);
        btnSubmit.setOnAction(e -> handleRegisterShipment());

        panel.getChildren().addAll(
                lblHeader, lblDesc,
                lblType, cmbShipmentType,
                gridStandard,
                gridVolumeFields,
                gridColdFields,
                liveBox,
                btnSubmit
        );

        toggleDynamicFormFields();
        return panel;
    }

    private void toggleDynamicFormFields() {
        String type = cmbShipmentType.getValue();
        if ("Cargo Volume".equals(type)) {
            gridVolumeFields.setVisible(true);
            gridVolumeFields.setManaged(true);
            gridColdFields.setVisible(false);
            gridColdFields.setManaged(false);
        } else if ("Cold-Chain".equals(type)) {
            gridVolumeFields.setVisible(false);
            gridVolumeFields.setManaged(false);
            gridColdFields.setVisible(true);
            gridColdFields.setManaged(true);
        } else {
            gridVolumeFields.setVisible(false);
            gridVolumeFields.setManaged(false);
            gridColdFields.setVisible(false);
            gridColdFields.setManaged(false);
        }
        updateLiveCalculation();
    }

    private void updateLiveCalculation() {
        try {
            double actualWeight = Double.parseDouble(txtActualWeight.getText().replace(',', '.'));
            double baseRate = Double.parseDouble(txtBaseRate.getText().replace(',', '.'));
            String type = cmbShipmentType.getValue();

            double chargeable = actualWeight;
            double totalCost = 0.0;

            if ("Regular Cargo".equals(type)) {
                chargeable = actualWeight;
                totalCost = chargeable * baseRate;
            } else if ("Cargo Volume".equals(type)) {
                double l = Double.parseDouble(txtLength.getText().replace(',', '.'));
                double w = Double.parseDouble(txtWidth.getText().replace(',', '.'));
                double h = Double.parseDouble(txtHeight.getText().replace(',', '.'));
                double pallet = Double.parseDouble(txtPalletFee.getText().replace(',', '.'));
                double volWeight = (l * w * h) / 6000.0;
                chargeable = Math.max(actualWeight, volWeight);
                totalCost = (chargeable * baseRate) + pallet;
            } else if ("Cold-Chain".equals(type)) {
                double surcharge = Double.parseDouble(txtCoolingSurcharge.getText().replace(',', '.'));
                chargeable = actualWeight;
                totalCost = actualWeight * (baseRate + surcharge);
            }

            lblPreviewChargeable.setText(String.format("%.1f kg", chargeable));
            lblPreviewCost.setText(CURRENCY_FORMAT.format(totalCost));
        } catch (Exception ignored) {
            lblPreviewChargeable.setText("-");
            lblPreviewCost.setText("-");
        }
    }

    private void handleRegisterShipment() {
        try {
            String trackingNo = txtTrackingNo.getText().trim().toUpperCase();
            String destCity = cmbDestCity.getEditor().getText() != null ? cmbDestCity.getEditor().getText().trim() : "";
            if (destCity.isEmpty() && cmbDestCity.getValue() != null) {
                destCity = cmbDestCity.getValue().trim();
            }
            String custName = txtCustName.getText().trim();
            String custPhone = txtCustPhone.getText().trim();
            String receiverName = txtReceiverName.getText().trim();
            String receiverAddr = txtReceiverAddr.getText().trim();

            if (trackingNo.isEmpty() || destCity.isEmpty() || custName.isEmpty() || receiverName.isEmpty() || receiverAddr.isEmpty()) {
                throw new InvalidShipmentException("Nomor resi, kota tujuan, pengirim, penerima, dan alamat lengkap penerima tidak boleh kosong.");
            }

            double actualWeight = Double.parseDouble(txtActualWeight.getText().replace(',', '.'));
            double baseRate = Double.parseDouble(txtBaseRate.getText().replace(',', '.'));
            int transitHours = Integer.parseInt(txtTransitHours.getText().trim());

            Customer sender = new Customer("CUST-" + System.currentTimeMillis() % 10000, custName, custPhone, receiverAddr);
            Shipment newShipment;

            String type = cmbShipmentType.getValue();
            if ("Regular Cargo".equals(type)) {
                newShipment = new RegularShipment(trackingNo, sender, receiverName, destCity, actualWeight, baseRate, transitHours);
            } else if ("Cargo Volume".equals(type)) {
                double l = Double.parseDouble(txtLength.getText().replace(',', '.'));
                double w = Double.parseDouble(txtWidth.getText().replace(',', '.'));
                double h = Double.parseDouble(txtHeight.getText().replace(',', '.'));
                double pallet = Double.parseDouble(txtPalletFee.getText().replace(',', '.'));
                newShipment = new CargoVolumeShipment(trackingNo, sender, receiverName, destCity, actualWeight, baseRate, transitHours, l, w, h, pallet);
            } else if ("Cold-Chain".equals(type)) {
                double targetTemp = Double.parseDouble(txtTargetTemp.getText().replace(',', '.'));
                double surcharge = Double.parseDouble(txtCoolingSurcharge.getText().replace(',', '.'));
                // Validasi bisnis transitHours > 24 melempar SpoilageRiskException
                newShipment = new ColdChainShipment(trackingNo, sender, receiverName, destCity, actualWeight, baseRate, transitHours, targetTemp, surcharge);
            } else {
                throw new InvalidShipmentException("Tipe pengiriman tidak dikenal.");
            }

            shipmentRepo.addShipment(newShipment);
            observableShipments.add(newShipment);

            // Bersihkan form
            txtTrackingNo.clear();
            cmbDestCity.setValue("Surabaya");
            txtCustName.clear();
            txtCustPhone.clear();
            txtReceiverName.clear();
            txtReceiverAddr.clear();

            updateKpiCards();
            updateStorageBadge();
            updateManifestSelection();

            showInfo("Pendaftaran Berhasil", "Kargo dengan nomor resi " + trackingNo + " berhasil didaftarkan ke sistem!");
        } catch (SpoilageRiskException e) {
            showError("Pelanggaran Batas Rantai Pendingin (Cold-Chain)", e.getMessage() + "\n\nSolusi: Kurangi estimasi waktu transit <= 24 jam.");
        } catch (InvalidShipmentException e) {
            showError("Validasi Data Gagal", e.getMessage());
        } catch (NumberFormatException e) {
            showError("Input Format Angka Tidak Valid", "Pastikan berat, tarif dasar, dan dimensi diisi dengan angka numerik yang valid.");
        } catch (Exception e) {
            showError("Kesalahan Sistem", e.getMessage());
        }
    }

    // ==========================================
    // 4. RIGHT PANEL: MANIFEST KURIR & MUATAN
    // ==========================================
    private VBox createManifestPanel() {
        VBox panel = new VBox(8);
        panel.getStyleClass().add("panel-card");
        panel.setPadding(new Insets(12, 14, 12, 14));

        Label lblHeader = new Label("Manifest Kurir & Uji Muatan Armada");
        lblHeader.getStyleClass().add("panel-header");
        lblHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lblDesc = new Label("Menerapkan Relasi Aggregation & OvercapacityException");
        lblDesc.getStyleClass().add("panel-description");
        lblDesc.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");

        // Pilih Manifest
        Label lblPick = createFieldLabel("Pilih Lembar Manifest Kurir:");

        cmbManifest = new ComboBox<>(observableManifests);
        cmbManifest.setMaxWidth(Double.MAX_VALUE);
        cmbManifest.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(DeliveryManifest item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getManifestId() + " [" + item.getTargetRegion() + "] - " + item.getCourier().getName() + " (Maks: " + item.getCourier().getMaxCapacityKg() + " kg)");
            }
        });
        cmbManifest.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(DeliveryManifest item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getManifestId() + " [" + item.getTargetRegion() + "] - " + item.getCourier().getName() + " (Maks: " + item.getCourier().getMaxCapacityKg() + " kg)");
            }
        });
        cmbManifest.setOnAction(e -> updateManifestSelection());

        // Card Info Kurir & Wilayah Rute
        VBox courierCard = new VBox(5);
        courierCard.setPadding(new Insets(8, 10, 8, 10));
        courierCard.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-background-radius: 8px; -fx-border-radius: 8px;");

        lblManifestRegion = new Label("WILAYAH RUTE: SURABAYA");
        lblManifestRegion.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-color: #0284c7; -fx-text-fill: white; -fx-padding: 4px 8px; -fx-background-radius: 4px;");

        lblCourierName = new Label("Kurir: -");
        lblCourierName.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #0f172a;");
        lblCourierPlate = new Label("Plat Nomor: -");
        lblCourierPlate.setStyle("-fx-font-size: 11px; -fx-text-fill: #334155; -fx-font-weight: 600;");

        lblManifestLoadRatio = new Label("Beban: 0 / 0 kg (0%)");
        lblManifestLoadRatio.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        pbManifestCapacity = new ProgressBar(0.0);
        pbManifestCapacity.setMaxWidth(Double.MAX_VALUE);

        courierCard.getChildren().addAll(lblManifestRegion, lblCourierName, lblCourierPlate, lblManifestLoadRatio, pbManifestCapacity);

        // Form Muat Kargo ke Manifest
        VBox assignBox = new VBox(5);
        assignBox.setPadding(new Insets(8, 10, 8, 10));
        assignBox.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fde68a; -fx-background-radius: 8px; -fx-border-radius: 8px;");

        Label lblAssignTitle = new Label("Muat Kargo ke Truk Manifest");
        lblAssignTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #78350f;");

        cmbShipmentToAssign = new ComboBox<>(observableShipments);
        cmbShipmentToAssign.setMaxWidth(Double.MAX_VALUE);
        cmbShipmentToAssign.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Shipment s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty || s == null ? "" : "[" + s.getTrackingNumber() + "] " + s.getDestinationCity() + " - " + String.format("%.1f kg", s.getChargeableWeight()));
            }
        });
        cmbShipmentToAssign.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Shipment s, boolean empty) {
                super.updateItem(s, empty);
                setText(empty || s == null ? "" : "[" + s.getTrackingNumber() + "] " + s.getDestinationCity() + " - " + String.format("%.1f kg", s.getChargeableWeight()));
            }
        });

        chkPriorityRoute = new CheckBox("Jalur Prioritas Pengantaran (Method Overloading)");
        chkPriorityRoute.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Button btnAssign = new Button("Muat Kargo ke Truk");
        btnAssign.getStyleClass().add("btn-warning");
        btnAssign.setMaxWidth(Double.MAX_VALUE);
        btnAssign.setOnAction(e -> handleAssignToManifest());

        assignBox.getChildren().addAll(lblAssignTitle, cmbShipmentToAssign, chkPriorityRoute, btnAssign);

        // Daftar Kargo di dalam Manifest
        Label lblListTitle = createFieldLabel("Daftar Kargo di Dalam Manifest Ini:");

        vBoxManifestItems = new VBox(4);
        ScrollPane scrollItems = new ScrollPane(vBoxManifestItems);
        scrollItems.setFitToWidth(true);
        scrollItems.setPrefHeight(130);
        scrollItems.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: #cbd5e1; -fx-border-radius: 6px;");

        Button btnNewManifest = new Button("+ Buka Manifest Armada Baru");
        btnNewManifest.getStyleClass().add("btn-secondary");
        btnNewManifest.setMaxWidth(Double.MAX_VALUE);
        btnNewManifest.setOnAction(e -> handleCreateNewManifestDialog());

        panel.getChildren().addAll(
                lblHeader, lblDesc,
                lblPick, cmbManifest,
                courierCard,
                assignBox,
                lblListTitle, scrollItems,
                btnNewManifest
        );

        if (!observableManifests.isEmpty()) {
            cmbManifest.setValue(observableManifests.get(0));
        }

        return panel;
    }

    private void updateManifestSelection() {
        DeliveryManifest m = cmbManifest.getValue();
        if (m == null) {
            lblManifestRegion.setText("WILAYAH RUTE: -");
            lblManifestRegion.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-color: #64748b; -fx-text-fill: white; -fx-padding: 4px 8px; -fx-background-radius: 4px;");
            lblCourierName.setText("Kurir: -");
            lblCourierPlate.setText("Plat Nomor: -");
            lblManifestLoadRatio.setText("Beban: 0 / 0 kg (0%)");
            pbManifestCapacity.setProgress(0.0);
            vBoxManifestItems.getChildren().clear();
            return;
        }

        String region = m.getTargetRegion() != null ? m.getTargetRegion() : "SEMUA";
        lblManifestRegion.setText("WILAYAH RUTE: " + region.toUpperCase());
        if ("Surabaya".equalsIgnoreCase(region)) {
            lblManifestRegion.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-color: #0284c7; -fx-text-fill: white; -fx-padding: 4px 8px; -fx-background-radius: 4px;");
        } else if ("Gresik".equalsIgnoreCase(region)) {
            lblManifestRegion.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-color: #059669; -fx-text-fill: white; -fx-padding: 4px 8px; -fx-background-radius: 4px;");
        } else {
            lblManifestRegion.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-color: #7c3aed; -fx-text-fill: white; -fx-padding: 4px 8px; -fx-background-radius: 4px;");
        }

        Courier c = m.getCourier();
        lblCourierName.setText("Kurir: " + c.getName() + " (" + c.getCourierId() + ")");
        lblCourierPlate.setText("Plat Armada: " + c.getVehiclePlate() + " | Kapasitas: " + c.getMaxCapacityKg() + " kg");

        double currentWeight = m.getTotalChargeableWeight();
        double maxWeight = c.getMaxCapacityKg();
        double ratio = currentWeight / maxWeight;

        lblManifestLoadRatio.setText(String.format("Beban Muatan: %.1f / %.1f kg (%.0f%%)", currentWeight, maxWeight, ratio * 100));
        pbManifestCapacity.setProgress(Math.min(1.0, ratio));

        if (ratio >= 0.9) {
            pbManifestCapacity.setStyle("-fx-accent: #ef4444;");
        } else if (ratio >= 0.7) {
            pbManifestCapacity.setStyle("-fx-accent: #f59e0b;");
        } else {
            pbManifestCapacity.setStyle("-fx-accent: #10b981;");
        }

        // Render List Item dengan Tombol Keluarkan
        vBoxManifestItems.getChildren().clear();
        List<Shipment> items = m.getShipments();

        if (items.isEmpty()) {
            Label lblEmpty = new Label("Belum ada kargo yang dimuat ke manifest ini.");
            lblEmpty.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic; -fx-padding: 8px;");
            vBoxManifestItems.getChildren().add(lblEmpty);
        } else {
            for (int i = 0; i < items.size(); i++) {
                Shipment s = items.get(i);
                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(4, 6, 4, 6));
                row.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-background-radius: 6px; -fx-border-radius: 6px;");

                Label lblItemInfo = new Label(String.format("%d. [%s] %s (%s)", i + 1, s.getTrackingNumber(), s.getDestinationCity(), s.getShipmentType()));
                lblItemInfo.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #0f172a;");

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Label lblItemWeight = new Label(String.format("%.1f kg", s.getChargeableWeight()));
                lblItemWeight.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a; -fx-font-size: 11px;");

                // Tombol Keluarkan (Membuktikan Relasi Aggregation)
                Button btnRemove = new Button("Keluarkan");
                btnRemove.getStyleClass().add("btn-danger");
                btnRemove.setOnAction(e -> {
                    m.removeShipment(s.getTrackingNumber());
                    shipmentRepo.setHasUnsavedChanges(true);
                    updateManifestSelection();
                    updateStorageBadge();
                    updateKpiCards();
                    tableShipments.refresh();
                });

                row.getChildren().addAll(lblItemInfo, sp, lblItemWeight, btnRemove);
                vBoxManifestItems.getChildren().add(row);
            }
        }
    }

    private void handleAssignToManifest() {
        DeliveryManifest m = cmbManifest.getValue();
        Shipment s = cmbShipmentToAssign.getValue();

        if (m == null || s == null) {
            showError("Pilihan Belum Lengkap", "Silakan pilih lembar manifest dan kargo yang ingin dimuat.");
            return;
        }

        boolean isPriority = chkPriorityRoute.isSelected();

        try {
            // Memanggil Overloaded Method addShipment(s, isPriority)
            m.addShipment(s, isPriority);
            shipmentRepo.setHasUnsavedChanges(true);

            updateManifestSelection();
            updateStorageBadge();
            updateKpiCards();
            tableShipments.refresh();

            showInfo("Kargo Dimuat", "Kargo [" + s.getTrackingNumber() + "] berhasil dimuat ke manifest " + m.getManifestId() + " (Wilayah " + m.getTargetRegion() + ")");
        } catch (RouteMismatchException e) {
            showError("Rute Wilayah Tidak Sesuai (Route Mismatch Exception)",
                    e.getMessage() + "\n\nSolusi: Pilih kargo dengan kota tujuan " + m.getTargetRegion() + " atau gunakan manifest armada wilayah " + s.getDestinationCity() + ".");
        } catch (OvercapacityException e) {
            showError("Kelebihan Kapasitas (Overcapacity Exception)", e.getMessage() + "\n\nSolusi: Pilih armada kurir dengan kapasitas lebih besar atau keluarkan sebagian muatan.");
        } catch (InvalidShipmentException e) {
            showError("Validasi Gagal", e.getMessage());
        }
    }

    private void handleCreateNewManifestDialog() {
        Dialog<DeliveryManifest> dialog = new Dialog<>();
        dialog.setTitle("Buka Manifest Baru");
        dialog.setHeaderText("Tambahkan Lembar Manifest untuk Armada Kurir");

        ButtonType btnCreate = new ButtonType("Buat Manifest", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCreate, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField txtId = new TextField("MNF-00" + (observableManifests.size() + 1));
        ComboBox<Courier> cmbC = new ComboBox<>(observableCouriers);
        if (!observableCouriers.isEmpty()) cmbC.setValue(observableCouriers.get(0));

        ComboBox<String> cmbRegion = new ComboBox<>(FXCollections.observableArrayList("Surabaya", "Gresik", "Sidoarjo", "Malang", "Jakarta", "Denpasar"));
        cmbRegion.setEditable(true);
        cmbRegion.setValue("Surabaya");

        grid.add(createFieldLabel("ID Manifest:"), 0, 0);
        grid.add(txtId, 1, 0);
        grid.add(createFieldLabel("Pilih Kurir:"), 0, 1);
        grid.add(cmbC, 1, 1);
        grid.add(createFieldLabel("Wilayah Rute:"), 0, 2);
        grid.add(cmbRegion, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnCreate) {
                try {
                    String reg = cmbRegion.getEditor().getText() != null ? cmbRegion.getEditor().getText().trim() : "";
                    if (reg.isEmpty() && cmbRegion.getValue() != null) {
                        reg = cmbRegion.getValue().trim();
                    }
                    DeliveryManifest newM = new DeliveryManifest(txtId.getText().trim(), cmbC.getValue(), reg);
                    manifestRepo.addManifest(newM);
                    return newM;
                } catch (Exception ex) {
                    showError("Gagal Membuat Manifest", ex.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<DeliveryManifest> result = dialog.showAndWait();
        result.ifPresent(m -> {
            observableManifests.add(m);
            cmbManifest.setValue(m);
            updateManifestSelection();
            updateKpiCards();
        });
    }

    // ==========================================
    // 5. BOTTOM PANEL: TABLEVIEW DAFTAR PENGIRIMAN
    // ==========================================
    private VBox createTablePanel() {
        VBox panel = new VBox(8);
        panel.getStyleClass().add("panel-card");
        panel.setPadding(new Insets(12, 14, 12, 14));

        // Header Table & Search Field
        HBox topTable = new HBox(12);
        topTable.setAlignment(Pos.CENTER_LEFT);

        Label lblTableTitle = new Label("Database Pengiriman Kargo Nusantara");
        lblTableTitle.getStyleClass().add("panel-header");
        lblTableTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblRegionFilter = createFieldLabel("Wilayah:");
        lblRegionFilter.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        cmbRegionFilter = new ComboBox<>(FXCollections.observableArrayList("Semua Wilayah", "Surabaya", "Gresik", "Sidoarjo", "Malang", "Jakarta", "Denpasar"));
        cmbRegionFilter.setValue("Semua Wilayah");
        cmbRegionFilter.setPrefWidth(140);

        txtSearchTable = new TextField();
        txtSearchTable.setPromptText("Cari Resi, Pengirim, Tujuan, atau Layanan...");
        txtSearchTable.setPrefWidth(280);

        topTable.getChildren().addAll(lblTableTitle, spacer, lblRegionFilter, cmbRegionFilter, txtSearchTable);

        // Setup TableView (Tinggi disesuaikan agar terlihat lega & tidak terjepit)
        tableShipments = new TableView<>();
        tableShipments.setPrefHeight(280);
        tableShipments.setMinHeight(240);

        TableColumn<Shipment, String> colResi = new TableColumn<>("No. Resi");
        colResi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTrackingNumber()));
        colResi.setPrefWidth(100);

        TableColumn<Shipment, String> colType = new TableColumn<>("Layanan");
        colType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getShipmentType()));
        colType.setPrefWidth(120);

        TableColumn<Shipment, String> colRoute = new TableColumn<>("Pengirim -> Tujuan");
        colRoute.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSender().getName() + " -> " + c.getValue().getReceiverName() + " (" + c.getValue().getDestinationCity() + ")"));
        colRoute.setPrefWidth(260);

        TableColumn<Shipment, String> colActualWeight = new TableColumn<>("Berat Fisik");
        colActualWeight.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f kg", c.getValue().getActualWeightKg())));
        colActualWeight.setPrefWidth(100);

        TableColumn<Shipment, String> colChargeableWeight = new TableColumn<>("Berat Tertagih");
        colChargeableWeight.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f kg", c.getValue().getChargeableWeight())));
        colChargeableWeight.setPrefWidth(110);

        TableColumn<Shipment, String> colTotalCost = new TableColumn<>("Total Biaya");
        colTotalCost.setCellValueFactory(c -> new SimpleStringProperty(CURRENCY_FORMAT.format(c.getValue().calculateTotalCost())));
        colTotalCost.setPrefWidth(130);

        TableColumn<Shipment, String> colLastLog = new TableColumn<>("Status Terakhir");
        colLastLog.setCellValueFactory(c -> {
            List<TrackingLog> logs = c.getValue().getLogs();
            if (logs == null || logs.isEmpty()) return new SimpleStringProperty("Diterbitkan");
            TrackingLog last = logs.get(logs.size() - 1);
            return new SimpleStringProperty(last.getDescription() + " (" + last.getLocation() + ")");
        });
        colLastLog.setPrefWidth(300);

        tableShipments.getColumns().addAll(colResi, colType, colRoute, colActualWeight, colChargeableWeight, colTotalCost, colLastLog);

        // Setup Filtering (Search Keyword & Filter Wilayah)
        filteredShipments = new FilteredList<>(observableShipments, p -> true);
        Runnable applyFilter = () -> {
            String keyword = txtSearchTable.getText();
            String region = cmbRegionFilter.getValue();
            filteredShipments.setPredicate(shipment -> {
                // 1. Filter Berdasarkan Wilayah
                if (region != null && !"Semua Wilayah".equalsIgnoreCase(region.trim())) {
                    if (shipment.getDestinationCity() == null || !shipment.getDestinationCity().equalsIgnoreCase(region.trim())) {
                        return false;
                    }
                }
                // 2. Filter Berdasarkan Keyword Pencarian
                if (keyword == null || keyword.trim().isEmpty()) return true;
                String lower = keyword.toLowerCase().trim();
                return shipment.getTrackingNumber().toLowerCase().contains(lower)
                        || shipment.getDestinationCity().toLowerCase().contains(lower)
                        || shipment.getSender().getName().toLowerCase().contains(lower)
                        || shipment.getReceiverName().toLowerCase().contains(lower)
                        || shipment.getShipmentType().toLowerCase().contains(lower);
            });
        };
        txtSearchTable.textProperty().addListener((observable, oldValue, newValue) -> applyFilter.run());
        cmbRegionFilter.setOnAction(e -> applyFilter.run());
        tableShipments.setItems(filteredShipments);

        // Action Buttons Bar under Table
        HBox actionRow = new HBox(10);
        actionRow.setAlignment(Pos.CENTER_RIGHT);

        Button btnTrack = new Button("Lihat / Update Tracking Log");
        btnTrack.getStyleClass().add("btn-secondary");
        btnTrack.setOnAction(e -> handleOpenTrackingDialog());

        Button btnDelete = new Button("Hapus Kargo");
        btnDelete.getStyleClass().add("btn-danger");
        btnDelete.setOnAction(e -> handleDeleteShipment());

        actionRow.getChildren().addAll(btnTrack, btnDelete);

        panel.getChildren().addAll(topTable, tableShipments, actionRow);
        return panel;
    }

    private void handleOpenTrackingDialog() {
        Shipment selected = tableShipments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Pilih Kargo", "Silakan pilih salah satu kargo pada tabel untuk melihat riwayat tracking.");
            return;
        }

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Riwayat Tracking - " + selected.getTrackingNumber());

        VBox content = new VBox(10);
        content.setPadding(new Insets(14));
        content.setPrefWidth(480);

        Label lblHead = new Label("Riwayat Perjalanan Resi [" + selected.getTrackingNumber() + "]");
        lblHead.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0f172a;");

        ListView<String> lvLogs = new ListView<>();
        lvLogs.setPrefHeight(180);
        Runnable refreshLogs = () -> {
            ObservableList<String> items = FXCollections.observableArrayList();
            for (TrackingLog log : selected.getLogs()) {
                items.add(log.toString());
            }
            lvLogs.setItems(items);
        };
        refreshLogs.run();

        // Form Tambah Log Baru
        VBox addLogBox = new VBox(5);
        addLogBox.setPadding(new Insets(8));
        addLogBox.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-background-radius: 6px;");

        TextField txtLoc = new TextField();
        txtLoc.setPromptText("Lokasi Terkini / Hub Transit");
        TextField txtStat = new TextField();
        txtStat.setPromptText("Keterangan Status");

        Button btnAddLog = new Button("Tambah Checkpoint Tracking");
        btnAddLog.getStyleClass().add("btn-primary");
        btnAddLog.setMaxWidth(Double.MAX_VALUE);
        btnAddLog.setOnAction(e -> {
            if (txtLoc.getText().trim().isEmpty() || txtStat.getText().trim().isEmpty()) {
                showError("Input Kosong", "Lokasi dan status tidak boleh kosong.");
                return;
            }
            selected.addTrackingUpdate(txtLoc.getText().trim(), txtStat.getText().trim());
            shipmentRepo.setHasUnsavedChanges(true);
            refreshLogs.run();
            txtLoc.clear();
            txtStat.clear();
            updateStorageBadge();
            tableShipments.refresh();
        });

        addLogBox.getChildren().addAll(createFieldLabel("Tambah Update Lokasi:"), txtLoc, txtStat, btnAddLog);

        content.getChildren().addAll(lblHead, lvLogs, addLogBox);

        Scene sc = new Scene(content);
        try {
            sc.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception ignored) {}
        dialog.setScene(sc);
        dialog.showAndWait();
    }

    private void handleDeleteShipment() {
        Shipment selected = tableShipments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Pilih Kargo", "Silakan pilih kargo yang ingin dihapus dari tabel.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Hapus");
        confirm.setHeaderText("Hapus data kargo " + selected.getTrackingNumber() + "?");
        confirm.setContentText("Data kargo ini akan dihapus dari sistem memori.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            shipmentRepo.removeShipment(selected.getTrackingNumber());
            observableShipments.remove(selected);

            // Bersihkan juga dari manifest jika ada
            for (DeliveryManifest m : observableManifests) {
                m.removeShipment(selected.getTrackingNumber());
            }

            updateKpiCards();
            updateStorageBadge();
            updateManifestSelection();
            showInfo("Data Dihapus", "Kargo " + selected.getTrackingNumber() + " berhasil dihapus.");
        }
    }

    // ==========================================
    // 6. PERSISTENSI FILE CSV & STATUS
    // ==========================================
    private void saveToCsv() {
        try {
            shipmentRepo.saveToFile(CSV_PATH);
            updateStorageBadge();
            showInfo("Penyimpanan Berhasil", "Seluruh data kargo berhasil disimpan ke berkas " + CSV_PATH);
        } catch (IOException e) {
            showError("Gagal Menyimpan File", e.getMessage());
        }
    }

    private void loadFromCsv() {
        if (shipmentRepo.hasUnsavedChanges()) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Konfirmasi Muat Ulang");
            confirm.setHeaderText("Ada perubahan data yang belum disimpan!");
            confirm.setContentText("Memuat ulang dari CSV akan menimpa seluruh perubahan saat ini. Lanjutkan?");
            Optional<ButtonType> res = confirm.showAndWait();
            if (!res.isPresent() || res.get() != ButtonType.OK) {
                return;
            }
        }

        try {
            int count = shipmentRepo.loadFromFile(CSV_PATH);
            observableShipments.setAll(shipmentRepo.getAllShipments());
            updateKpiCards();
            updateStorageBadge();
            updateManifestSelection();
            tableShipments.refresh();
            showInfo("Muat Ulang Berhasil", "Berhasil memuat " + count + " data kargo dari file " + CSV_PATH);
        } catch (FileNotFoundException e) {
            showError("Berkas Tidak Ditemukan", CSV_PATH);
        } catch (Exception e) {
            showError("Gagal Membaca File", e.getMessage());
        }
    }

    private void updateStorageBadge() {
        if (shipmentRepo.hasUnsavedChanges()) {
            lblStorageBadge.setText("Ada Perubahan Belum Disimpan");
            lblStorageBadge.getStyleClass().clear();
            lblStorageBadge.getStyleClass().add("badge-unsaved");
        } else {
            lblStorageBadge.setText("Tersimpan di CSV");
            lblStorageBadge.getStyleClass().clear();
            lblStorageBadge.getStyleClass().add("badge-saved");
        }
    }

    private void updateKpiCards() {
        List<Shipment> list = shipmentRepo.getAllShipments();
        double totalWeight = 0;
        double totalRevenue = 0;

        for (Shipment s : list) {
            totalWeight += s.getChargeableWeight();
            totalRevenue += s.calculateTotalCost();
        }

        lblKpiShipments.setText(String.valueOf(list.size()));
        lblKpiWeight.setText(String.format("%.1f kg", totalWeight));
        lblKpiRevenue.setText(CURRENCY_FORMAT.format(totalRevenue));
        lblKpiManifests.setText(observableManifests.size() + " Manifest");
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showInfo(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // ==========================================
    // 7. DIALOG REKAP LAPORAN HARIAN & BULANAN
    // ==========================================
    private void showReportDialog(Stage owner) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(owner);
        dialog.setTitle("Rekap Laporan Harian & Bulanan - Nusantara Cargo");

        VBox root = new VBox(14);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f8fafc;");

        // Header
        VBox titleBox = new VBox(2);
        Label lblTitle = new Label("Rekapitulasi Laporan Kargo & Omzet");
        lblTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lblSub = new Label("Pilih periode tanggal harian atau bulan untuk melihat total transaksi, volume tertagih, dan omzet.");
        lblSub.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");
        titleBox.getChildren().addAll(lblTitle, lblSub);

        // Filter Bar (Mode Toggle & DatePicker)
        HBox filterBar = new HBox(14);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(10, 14, 10, 14));
        filterBar.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 8px; -fx-background-radius: 8px;");

        Label lblType = new Label("Periode:");
        lblType.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-font-size: 12px;");

        ToggleGroup reportTypeGroup = new ToggleGroup();
        RadioButton rbDaily = new RadioButton("Harian");
        rbDaily.setToggleGroup(reportTypeGroup);
        rbDaily.setSelected(true);
        rbDaily.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        RadioButton rbMonthly = new RadioButton("Bulanan");
        rbMonthly.setToggleGroup(reportTypeGroup);
        rbMonthly.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        Separator sep = new Separator(javafx.geometry.Orientation.VERTICAL);
        sep.setPrefHeight(20);

        Label lblDate = new Label("Tanggal/Bulan:");
        lblDate.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-font-size: 12px;");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(150);

        filterBar.getChildren().addAll(lblType, rbDaily, rbMonthly, sep, lblDate, datePicker);

        // Preview TextArea
        TextArea txtReport = new TextArea();
        txtReport.setEditable(false);
        txtReport.setPrefRowCount(18);
        txtReport.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px; -fx-text-fill: #0f172a; -fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 8px;");
        VBox.setVgrow(txtReport, Priority.ALWAYS);

        // Update action
        Runnable updateReportAction = () -> {
            LocalDate selectedDate = datePicker.getValue();
            if (selectedDate == null) {
                selectedDate = LocalDate.now();
                datePicker.setValue(selectedDate);
            }

            if (rbDaily.isSelected()) {
                String report = shipmentRepo.getDailyReport(selectedDate);
                txtReport.setText(report);
            } else {
                YearMonth ym = YearMonth.from(selectedDate);
                String report = shipmentRepo.getMonthlyReport(ym);
                txtReport.setText(report);
            }
        };

        rbDaily.setOnAction(e -> updateReportAction.run());
        rbMonthly.setOnAction(e -> updateReportAction.run());
        datePicker.setOnAction(e -> updateReportAction.run());

        // Jalankan initial render
        updateReportAction.run();

        // Bottom Actions
        HBox bottomBar = new HBox(12);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        Button btnExport = new Button("Export Laporan (.txt)");
        btnExport.getStyleClass().add("btn-warning");
        btnExport.setOnAction(e -> {
            LocalDate selectedDate = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Simpan Berkas Rekap Laporan");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text File (*.txt)", "*.txt"));

            String defaultFileName;
            if (rbDaily.isSelected()) {
                defaultFileName = "laporan_kargo_harian_" + selectedDate.toString() + ".txt";
            } else {
                defaultFileName = "laporan_kargo_bulanan_" + YearMonth.from(selectedDate).toString() + ".txt";
            }
            fileChooser.setInitialFileName(defaultFileName);

            File targetFile = fileChooser.showSaveDialog(dialog);
            if (targetFile != null) {
                try {
                    shipmentRepo.exportReportToTxt(targetFile.getAbsolutePath(), txtReport.getText());
                    showInfo("Export Berhasil", "Laporan berhasil diekspor ke:\n" + targetFile.getAbsolutePath());
                } catch (IOException ex) {
                    showError("Gagal Ekspor Laporan", "Terjadi kesalahan saat menyimpan berkas:\n" + ex.getMessage());
                }
            }
        });

        Button btnClose = new Button("Tutup");
        btnClose.getStyleClass().add("btn-secondary");
        btnClose.setOnAction(e -> dialog.close());

        bottomBar.getChildren().addAll(btnExport, btnClose);

        root.getChildren().addAll(titleBox, filterBar, txtReport, bottomBar);

        Scene scene = new Scene(root, 800, 580);
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception ignored) {}

        dialog.setScene(scene);
        dialog.showAndWait();
    }
}
