package com.tbd.forkfront;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

public class Log
{
	private static final String PREF_NAME = "evilhack-log";
	private static final String PREF_RUNNING = "running";
	private static final String SESSION_FILE = "session.log";
	private static final int MAX_BYTES = 256 * 1024;

	private static Context sContext;
	private static OutputStream sSession;
	private static long sSessionBytes;
	private static String sWhere = "(no log)";

	// ____________________________________________________________________________________
	// Start a new session log in the app's private folder. Normal play writes
	// nothing the user can see. The log is copied to Downloads (or the app's
	// external folder) only if the app crashes.
	public static void init(Context context)
	{
		sContext = context.getApplicationContext();
		if(sContext == null)
			return;

		// A session that never paused or exited died without warning. Publish
		// its log so the player can report the crash.
		SharedPreferences prefs = sContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
		if(prefs.getBoolean(PREF_RUNNING, false))
			promoteSessionLog();
		prefs.edit().putBoolean(PREF_RUNNING, true).commit();

		try
		{
			sSession = new FileOutputStream(new File(sContext.getFilesDir(), SESSION_FILE), false);
			sSessionBytes = 0;
		}
		catch(Throwable t)
		{
			sSession = null;
		}
	}

	// ____________________________________________________________________________________
	// Remember whether the app is running normally. The app pauses before it
	// goes to the background or exits; a crash skips that step.
	public static void setRunning(boolean running)
	{
		Context context = sContext;
		if(context == null)
			return;
		context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
			.edit().putBoolean(PREF_RUNNING, running).commit();
	}

	// ____________________________________________________________________________________
	public static String where()
	{
		return sWhere;
	}

	// ____________________________________________________________________________________
	public static synchronized void print(String string)
	{
		writeLine(string, false);
	}

	// ____________________________________________________________________________________
	public static void print(int i)
	{
		print(Integer.toString(i));
	}

	// ____________________________________________________________________________________
	private static synchronized void writeLine(String string, boolean force)
	{
		if(DEBUG.isOn() && string != null)
			android.util.Log.i("NetHack", string);
		if(sSession == null || string == null)
			return;
		try
		{
			byte[] data = (string + "\n").getBytes("UTF-8");
			if(!force && sSessionBytes + data.length > MAX_BYTES)
				return;
			sSession.write(data);
			sSessionBytes += data.length;
		}
		catch(Throwable t)
		{
		}
	}

	// ____________________________________________________________________________________
	// Called from the uncaught exception handler: add the stack trace and save
	// the session log where the user can find it.
	public static void crash(Throwable e)
	{
		StringWriter sw = new StringWriter();
		e.printStackTrace(new PrintWriter(sw));
		writeLine("CRASH: " + sw.toString(), true);
		promoteSessionLog();
	}

	// ____________________________________________________________________________________
	private static synchronized void promoteSessionLog()
	{
		Context context = sContext;
		if(context == null)
			return;

		if(sSession != null)
		{
			try
			{
				sSession.close();
			}
			catch(Throwable t)
			{
			}
			sSession = null;
		}

		File file = new File(context.getFilesDir(), SESSION_FILE);
		byte[] data = null;
		if(file.isFile() && file.length() > 0)
		{
			try
			{
				data = readFile(file);
			}
			catch(Throwable t)
			{
				data = null;
			}
		}
		if(data != null && data.length > 0)
			writeCrashFile(context, data);
		file.delete();
		setRunning(false);
	}

	// ____________________________________________________________________________________
	private static byte[] readFile(File file) throws IOException
	{
		FileInputStream in = new FileInputStream(file);
		try
		{
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			byte[] buf = new byte[8192];
			int n;
			while((n = in.read(buf)) > 0)
				out.write(buf, 0, n);
			return out.toByteArray();
		}
		finally
		{
			try
			{
				in.close();
			}
			catch(IOException e)
			{
			}
		}
	}

	// ____________________________________________________________________________________
	// On Android 10 and newer the log goes to the public Downloads folder, so
	// it can be found without a cable. Otherwise it goes to the app's own
	// external folder.
	private static void writeCrashFile(Context context, byte[] data)
	{
		OutputStream stream = null;
		String where = null;

		if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
		{
			try
			{
				ContentValues values = new ContentValues();
				values.put(MediaStore.MediaColumns.DISPLAY_NAME, "evilhack-log.txt");
				values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
				values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
				Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
				if(uri != null)
				{
					stream = context.getContentResolver().openOutputStream(uri, "wt");
					where = "Downloads/evilhack-log.txt";
				}
			}
			catch(Throwable t)
			{
				stream = null;
			}
		}

		if(stream == null)
		{
			try
			{
				File dir = context.getExternalFilesDir(null);
				if(dir == null)
					dir = context.getFilesDir();
				File file = new File(dir, "nethack.log");
				stream = new FileOutputStream(file, false);
				where = file.getAbsolutePath();
			}
			catch(Throwable t)
			{
				stream = null;
			}
		}

		if(stream == null)
			return;
		try
		{
			stream.write(data);
			stream.flush();
		}
		catch(Throwable t)
		{
		}
		try
		{
			stream.close();
		}
		catch(Throwable t)
		{
		}
		if(where != null)
			sWhere = where;
	}
}
