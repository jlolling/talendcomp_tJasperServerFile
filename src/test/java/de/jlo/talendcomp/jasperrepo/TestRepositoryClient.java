package de.jlo.talendcomp.jasperrepo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.Socket;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.core.config.Configurator;
import org.junit.AfterClass;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import com.fasterxml.jackson.databind.JsonNode;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestRepositoryClient {
	
	private static RepositoryClient rc = null;
	
	/**
	 * The tests need a JasperReports Server at localhost:8080 with the sample data.
	 * Without a running server they are skipped.
	 */
	private static void assumeServerRunning() {
		boolean running = false;
		try (Socket socket = new Socket()) {
			socket.connect(new InetSocketAddress("localhost", 8080), 1000);
			running = true;
		} catch (Exception e) {
			running = false;
		}
		Assume.assumeTrue("JasperReports Server is not running at localhost:8080", running);
	}

	@BeforeClass
	public static void test01Connect() throws Exception {
		assumeServerRunning();
		Configurator.setRootLevel(Level.DEBUG);
		System.out.println("Connect to server...");
		rc = new RepositoryClient();
		rc.setTimeout(10000);
		rc.setOverwrite(true);
		String serverUrl = "http://localhost:8080/jasperserver";
		String user = "jasperadmin";
		String passwd = "jasperadmin";
		rc.init(serverUrl, user, passwd);
		JsonNode info = rc.getServerInfo();
		System.out.println("Repository client connected. server: " + info);
	}
	
	@AfterClass
	public static void close() throws Exception {
		if (rc != null) {
			System.out.println("Close client...");
			rc.close();
		}
	}
	
	@Test
	public void test02DownloadFile() throws Exception {
		String localDir = "/Users/jlolling/development/testdata/jasper/download_test/";
		String jasperFileName = "overrides_custom.css";
		File f = rc.download("/themes/default/" + jasperFileName, localDir, null, true, true);
		System.out.println("Received file: " + f.getAbsolutePath());
		assertEquals("Wrong path", localDir + jasperFileName, f.getAbsolutePath());
		assertTrue(f.canRead());
	}
	
	@Test
	public void test03Exist() throws Exception {
		String resourceId = "/reports/interactive/TableReport";
		boolean exists = rc.exist(resourceId);
		assertTrue(exists);
		resourceId = "/reports/interactive/TableReportX";
		exists = rc.exist(resourceId);
		assertTrue(exists == false);
	}
	
	@Test
	public void test04Info() throws Exception {
		String resourceId = "/reports/interactive/TableReport";
		JsonNode json = rc.info(resourceId, false);
		System.out.println(json);
		assertTrue(json != null);
	}
	
	@Test
	public void test05InfoBinary() throws Exception {
		String resourceId = "/themes/default/overrides_custom.css";
		JsonNode json = rc.info(resourceId, false);
		System.out.println(json);
		assertTrue(json != null);
	}

	@Test
	public void test061UploadContentResource() throws Exception {
		String filePath = "/Users/jlolling/development/testdata/jasper/barcode_test.pdf";
		String description = "Upload Test time: " + System.currentTimeMillis();
		String targetFolderId = "/ContentFiles/pdf";
		JsonNode json = rc.upload(filePath, targetFolderId, description);
		System.out.println(json);
		assertTrue(true);
	}

	@Test
	public void test063UploadContentResourceWithRenamedId() throws Exception {
		String filePath = "/Users/jlolling/development/testdata/jasper/barcode_test#1.pdf";
		String description = "Upload Test time: " + System.currentTimeMillis();
		String targetFolderId = "/ContentFiles/pdf";
		JsonNode json = rc.upload(filePath, targetFolderId, description);
		System.out.println(json);
		assertEquals("ResourceID wrong", targetFolderId + "/barcode_test_1.pdf", json.get("uri").textValue());
		assertEquals("Label wrong", "barcode_test#1.pdf", json.get("label").textValue());
	}

	@Test
	public void test062UploadResourceFile() throws Exception {
		String filePath = "/Users/jlolling/development/testdata/jasper/barcode_test.jrxml";
		String description = "Upload Test time: " + System.currentTimeMillis();
		String targetFolderId = "/ContentFiles/pdf";
		JsonNode json = rc.upload(filePath, targetFolderId, description);
		System.out.println(json);
		assertTrue(true);
	}

	@Test
	public void test062UploadResourceFileExcel() throws Exception {
		String filePath = "/Users/jan/Desktop/diff_rep_136743188_tontraegerhersteller_2016_2#2016_4.xlsx";
		String description = "Upload Test time: " + System.currentTimeMillis();
		String targetFolderId = "/ContentFiles/xls";
		JsonNode json = rc.upload(filePath, targetFolderId, description);
		System.out.println(json);
		assertTrue(true);
	}

	@Test
	public void test062UploadResourceFileZIP() throws Exception {
		String filePath = "/Users/jan/Desktop/GVL-producer_detail_report_files_2016-1--139336343.pdf";
		String description = "Upload Test time: " + System.currentTimeMillis();
		String targetFolderId = "/ContentFiles/xls";
		JsonNode json = rc.upload(filePath, targetFolderId, description);
		System.out.println(json);
		assertTrue(true);
	}

	@Test
	public void test062UploadResourceFileLargePDF() throws Exception {
		String filePath = "/Users/jan/Desktop/IT-VPNSophos-030819-0936-172.pdf";
		String description = "Upload Test time: " + System.currentTimeMillis();
		String targetFolderId = "/ContentFiles/pdf";
		JsonNode json = rc.upload(filePath, targetFolderId, description);
		System.out.println(json);
		assertTrue(true);
	}

	@Test
	public void test07Exist() throws Exception {
		String resourceId = "/ContentFiles/pdf/barcode_test.pdf";
		boolean exists = rc.exist(resourceId);
		assertTrue(exists);
	}

	@Test
	public void test08Copy() throws Exception {
		String resourceId = "/ContentFiles/pdf/barcode_test.pdf";
		String targetFolderUri = "/ContentFiles/pdf/copied";
		JsonNode json = rc.copy(resourceId, targetFolderUri);
		System.out.println(json);
		assertTrue(json != null);
	}

	@Test
	public void test09List() throws Exception {
		String resourceId = "/ContentFiles/pdf";
		JsonNode json = rc.list(resourceId, null, false);
		System.out.println(json);
		while (rc.next()) {
			System.out.println(rc.getCurrentUri());
		}
		assertTrue(json != null);
	}

	@Test
	public void test111Move() throws Exception {
		String resourceId = "/ContentFiles/pdf/barcode_test.pdf";
		String targetFolderUri = "/ContentFiles/pdf/moved";
		JsonNode json = rc.move(resourceId, targetFolderUri);
		System.out.println(json);
		assertTrue(json != null);
	}

	@Test
	public void test112Move() throws Exception {
		String resourceId = "/ContentFiles/pdf/barcode_test.jrxml";
		String targetFolderUri = "/ContentFiles/pdf/moved";
		JsonNode json = rc.move(resourceId, targetFolderUri);
		System.out.println(json);
		assertTrue(json != null);
	}

	@Test
	public void test121Delete() throws Exception {
		String targetFolderUri = "/ContentFiles/pdf/moved/barcode_test.pdf";
		rc.delete(targetFolderUri);
		assertTrue(true);
	}

	@Test
	public void test122Delete() throws Exception {
		String targetFolderUri = "/ContentFiles/pdf/moved/barcode_test.jrxml";
		rc.delete(targetFolderUri);
		assertTrue(true);
	}

}