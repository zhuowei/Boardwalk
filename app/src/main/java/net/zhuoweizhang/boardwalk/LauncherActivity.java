package net.zhuoweizhang.boardwalk;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;

import android.provider.OpenableColumns;


import net.zhuoweizhang.boardwalk.util.PlatformUtils;

public class LauncherActivity extends Activity implements View.OnClickListener, LaunchMinecraftTask.Listener,
	AdapterView.OnItemSelectedListener {

	public static final String[] versionsSupported = {"1.9"};

	public TextView usernameText, passwordText;
	public Button loginButton;
	public TextView progressText;
	public ProgressBar progressBar;
	public Button playButton;
	public TextView recommendationText;
	public boolean refreshedToken = false;
	public boolean isLaunching = false;
	public Button logoutButton;
	public Button importCredentialsButton;
	public Button importResourcePackButton;
	public Spinner versionSpinner;
	public List<String> versionsStringList = new ArrayList<String>();
	public ArrayAdapter<String> versionSpinnerAdapter;

	public static final int REQUEST_BROWSE_FOR_CREDENTIALS = 1013; // date when this constant was added
	public static final int REQUEST_BROWSE_FOR_RESOURCE_PACK = 1014;

	private Handler handler = new Handler() {
		@Override
		public void handleMessage(Message msg) {
			enableLaunchButton();
		}
	};

	public void onCreate(Bundle icicle) {
		super.onCreate(icicle);
		setContentView(R.layout.launcher_layout);
		loginButton = (Button) findViewById(R.id.launcher_login_button);
		usernameText = (TextView) findViewById(R.id.launcher_username_text);
		passwordText = (TextView) findViewById(R.id.launcher_password_text);
		progressText = (TextView) findViewById(R.id.launcher_progress_text);
		progressBar = (ProgressBar) findViewById(R.id.launcher_progress_bar);
		loginButton.setOnClickListener(this);
		playButton = (Button) findViewById(R.id.launcher_play_button);
		playButton.setOnClickListener(this);
		recommendationText = (TextView) findViewById(R.id.launcher_recommendation_text);
		logoutButton = (Button) findViewById(R.id.launcher_logout_button);
		logoutButton.setOnClickListener(this);
		importCredentialsButton = (Button) findViewById(R.id.launcher_import_credentials_button);
		importCredentialsButton.setOnClickListener(this);
		importResourcePackButton = (Button) findViewById(R.id.launcher_import_resource_pack_button);
		importResourcePackButton.setOnClickListener(this);
		versionSpinner = (Spinner) findViewById(R.id.launcher_version_spinner);
		versionSpinner.setOnItemSelectedListener(this);
		updateVersionSpinner();
		updateUiWithLoginStatus();
		updateRecommendationText();
		playButton.setEnabled(false);
		handler.sendEmptyMessageDelayed(1337, 1000*30); // 30 seconds

		refreshToken();
		if (new File("/sdcard/boardwalk/debugconsole").exists()) {
			RemoteDebugConsole.start();
		}
	}

	@Override
	protected void onPause() {

		super.onPause();
		SharedPreferences prefs = this.getSharedPreferences("launcher_prefs", 0);
		prefs.edit().putString("auth_lastEmail", usernameText.getText().toString()).apply();
	}

	@Override
	protected void onResume() {
		super.onResume();
		usernameText.setText(getSharedPreferences("launcher_prefs", 0).getString("auth_lastEmail", ""));

	}

	@Override
	protected void onDestroy() {

		super.onDestroy();
	}

	public void updateUiWithLoginStatus() {
		boolean loggedIn = isLoggedIn();
		// Keep the original Boardwalk login form visible when no account is signed in.
		usernameText.setVisibility(View.VISIBLE);
		usernameText.setEnabled(!loggedIn);
		passwordText.setVisibility(loggedIn ? View.GONE : View.VISIBLE);
		playButton.setText(getResources().getText(loggedIn? (refreshedToken? R.string.play_regular : R.string.play_offline)
			: R.string.play_demo));
		loginButton.setVisibility(loggedIn? View.GONE: View.VISIBLE);
		logoutButton.setVisibility(loggedIn? View.VISIBLE: View.GONE);
		importCredentialsButton.setVisibility(loggedIn? View.GONE: View.VISIBLE);
	}

	public void onClick(View v) {
		if (v == loginButton) {
			doLogin();
		} else if (v == playButton) {
			doPreLaunch();
		} else if (v == logoutButton) {
			doLogout();
		} else if (v == importCredentialsButton) {
			doBrowseForCredentials();
		} else if (v == importResourcePackButton) {
			doBrowseForResourcePack();
		}
	}

	public void doLogin() {
		new LoginTask(this).execute(usernameText.getText().toString(), passwordText.getText().toString());
	}

	public void doPreLaunch() {
		doLaunch();
	}
	public void doLaunch() {
		isLaunching = true;

		progressBar.setVisibility(View.VISIBLE);
		loginButton.setVisibility(View.GONE);
		logoutButton.setVisibility(View.GONE);
		playButton.setVisibility(View.GONE);
		versionSpinner.setVisibility(View.GONE);
		importCredentialsButton.setVisibility(View.GONE);
		importResourcePackButton.setVisibility(View.GONE);
		new LaunchMinecraftTask(this, this).execute();
	}

	public void onProgressUpdate(String s) {
		progressText.setText(s);
	}

	public boolean isLoggedIn() {
		return getSharedPreferences("launcher_prefs", 0).getString("auth_accessToken", null) != null;
	}

	public void updateRecommendationText() {
		StringBuilder builder = new StringBuilder();
		if (PlatformUtils.getNumCores() < 2) {
			builder.append(getResources().getText(R.string.recommendation_dual_core)).append("\n");
		}
		/*if (PlatformUtils.getTotalMemory() < (900000L * 1024L)) { // 900MB
			builder.append(getResources().getText(R.string.recommendation_memory)).append("\n");
		}*/
		if (DalvikTweaks.isDalvik() && new File("/system/lib/libart.so").exists()) {
			builder.append(getResources().getText(R.string.recommendation_art)).append("\n");
		}
		recommendationText.setText(builder.toString());
	}

	public void onBackPressed() {
		if (isLaunching) return;
		super.onBackPressed();
	}

	private void doLogout() {
		getSharedPreferences("launcher_prefs", 0).edit().
			remove("auth_accessToken").
			remove("auth_profile_name").
			remove("auth_profile_id").
			apply();
		updateUiWithLoginStatus();
	}

	public void onLaunchError() {
		isLaunching = false;
		playButton.setVisibility(View.VISIBLE);
		importResourcePackButton.setVisibility(View.VISIBLE);
		versionSpinner.setVisibility(View.VISIBLE);

		progressBar.setVisibility(View.GONE);
		updateUiWithLoginStatus();
	}

	public boolean onCreateOptionsMenu(Menu menu) {
		menu.add(getResources().getString(R.string.about_app));
		/*if (Build.VERSION.SDK_INT >= 16) { // Jelly Bean
			menu.add(getResources().getString(R.string.export_log));
		}*/
		return true;
	}

	public boolean onOptionsItemSelected(MenuItem item) {
		CharSequence itemName = item.getTitle();
		if (itemName.equals(getResources().getString(R.string.about_app))) {
			startActivity(new Intent(this, AboutAppActivity.class));
			return true;
		} else if (itemName.equals(getResources().getString(R.string.export_log))) {
			doExportLog();
			return true;
		} else {
			return super.onOptionsItemSelected(item);
		}
	}

	public void doBrowseForCredentials() {
		new AlertDialog.Builder(this).setMessage(R.string.login_import_credentials_info).
			setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialogI, int button) {
						Intent target = new Intent(Intent.ACTION_OPEN_DOCUMENT);
						target.addCategory(Intent.CATEGORY_OPENABLE);
						target.setType("application/json");
						startActivityForResult(target, REQUEST_BROWSE_FOR_CREDENTIALS);
					}
			}).
			setNegativeButton(android.R.string.cancel, null).
			show();
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		switch (requestCode) {
			case REQUEST_BROWSE_FOR_CREDENTIALS:
				if (resultCode == RESULT_OK) {  
					final Uri uri = data.getData();
					File file = copyUriToCache(uri, "credentials.json");
					if (file != null) new ImportVanillaAuthTask(this).execute(file.getAbsolutePath());
					else progressText.setText("Unable to read selected credentials file");
				}
				break;
			case REQUEST_BROWSE_FOR_RESOURCE_PACK:
				if (resultCode == RESULT_OK) {
					final Uri uri = data.getData();
					File file = copyUriToCache(uri, getDisplayName(uri, "resource-pack.zip"));
					if (file != null) new ImportResourcePackTask(this).execute(file);
					else progressText.setText("Unable to read selected resource pack");
				}
				break;
			default:
				super.onActivityResult(requestCode, resultCode, data);
				break;
		}
	}

	public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
		if (parent == versionSpinner) {
			String theVersion = versionsStringList.get(position);
			SharedPreferences prefs = this.getSharedPreferences("launcher_prefs", 0);
			if (prefs.getString("selected_version", MainActivity.VERSION_TO_LAUNCH).equals(theVersion)) return;
			prefs.edit().putString("selected_version", theVersion).apply();
			System.out.println("Version: " + theVersion);
			if (theVersion.equals("1.8") && DalvikTweaks.isDalvik()) {
				new AlertDialog.Builder(this).setMessage("Minecraft 1.8 is unplayable on Dalvik due to severe lag" +
					" and two-minute startup times. Please use a device with ART."+
					" Launching 1.8 on Dalvik may work, but this is completely unsupported."+
					" It is strongly recommended that you launch 1.7.10 instead.").
					setPositiveButton(android.R.string.ok, null).
					show();
			}
		}
	}
	public void onNothingSelected(AdapterView<?> parent) {
	}


	private void doExportLog() {
		try {
			Runtime.getRuntime().exec(new String[] {"logcat", "-d", "-f", "/sdcard/boardwalk/log.txt"});
			progressText.setText("Log exported to /sdcard/boardwalk/log.txt");			
		} catch (Exception e) {
			e.printStackTrace();
			// Sigh.
		}
	}

	private void doBrowseForResourcePack() {
		Intent target = new Intent(Intent.ACTION_OPEN_DOCUMENT);
		target.addCategory(Intent.CATEGORY_OPENABLE);
		target.setType("application/zip");
		startActivityForResult(target, REQUEST_BROWSE_FOR_RESOURCE_PACK);
	}


	private String getDisplayName(Uri uri, String fallback) {
		if (uri == null) return fallback;
		android.database.Cursor cursor = null;
		try {
			cursor = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null);
			if (cursor != null && cursor.moveToFirst()) {
				int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
				if (index >= 0) {
					String name = cursor.getString(index);
					if (name != null && !name.trim().isEmpty()) return new File(name).getName();
				}
			}
		} catch (Exception e) {
			android.util.Log.w("Boardwalk", "Unable to read selected file name", e);
		} finally {
			if (cursor != null) cursor.close();
		}
		return fallback;
	}

	private File copyUriToCache(Uri uri, String fileName) {
		if (uri == null) return null;
		File dir = new File(getCacheDir(), "imports");
		if (!dir.exists() && !dir.mkdirs()) return null;
		File out = new File(dir, new File(fileName).getName());
		try (InputStream in = getContentResolver().openInputStream(uri);
			 OutputStream stream = new FileOutputStream(out)) {
			if (in == null) return null;
			byte[] buffer = new byte[8192];
			int count;
			while ((count = in.read(buffer)) != -1) stream.write(buffer, 0, count);
			stream.flush();
			return out;
		} catch (Exception e) {
			android.util.Log.e("Boardwalk", "Unable to copy selected file", e);
			if (out.exists()) out.delete();
			return null;
		}
	}

	private void updateVersionSpinner() {
		versionsStringList.addAll(Arrays.asList(versionsSupported));
		String selectedVersion = getSharedPreferences("launcher_prefs", 0).
			getString("selected_version", MainActivity.VERSION_TO_LAUNCH);
		if (!versionsStringList.contains(selectedVersion)) versionsStringList.add(selectedVersion);
		versionSpinnerAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, versionsStringList);
		versionSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
		versionSpinner.setAdapter(versionSpinnerAdapter);

		versionSpinner.setSelection(versionsStringList.indexOf(selectedVersion));
		new RefreshVersionListTask(this).execute();
	}

	public void addToVersionSpinner(List<String> newVersions) {
		String selectedVersion = getSharedPreferences("launcher_prefs", 0).
			getString("selected_version", MainActivity.VERSION_TO_LAUNCH);
		versionsStringList.clear();
		versionsStringList.addAll(newVersions);

		int selectedVersionIndex = versionsStringList.indexOf(selectedVersion);
		System.out.println("Selected version: " + selectedVersion + " index: " + selectedVersionIndex);
		versionSpinnerAdapter.notifyDataSetChanged();
		versionSpinner.setSelection(selectedVersionIndex);
	}

	private void enableLaunchButton() {
		playButton.setEnabled(true);
	}

	private void refreshToken() {
		if (!isLoggedIn()) return;
		new RefreshAuthTokenTask(this).execute();
	}


}
