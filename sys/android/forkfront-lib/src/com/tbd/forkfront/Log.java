package com.tbd.forkfront;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;

public class Log
{
	private static OutputStream sStream;
	private static String sWhere = "(no log)";

	// ____________________________________________________________________________________
	// Open the log file. On Android 10 and newer it goes to the public Downloads
	// folder, so it can be found without a cable. Otherwise it goes to the app's
	// own external folder.
	public static void init(Context context)
	{
		if(sStream != null)
			return;
		close();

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
					sStream = context.getContentResolver().openOutputStream(uri, "wt");
					sWhere = "Downloads/evilhack-log.txt";
				}
			}
			catch(Throwable t)
			{
				sStream = null;
			}
		}

		if(sStream == null)
		{
			try
			{
				File dir = context.getExternalFilesDir(null);
				if(dir == null)
					dir = context.getFilesDir();
				File file = new File(dir, "nethack.log");
				sStream = new FileOutputStream(file, true);
				sWhere = file.getAbsolutePath();
			}
			catch(Throwable t)
			{
				sStream = null;
			}
		}
	}

	// ____________________________________________________________________________________
	private static void close()
	{
		if(sStream != null)
		{
			try
			{
				sStream.close();
			}
			catch(Throwable t)
			{
			}
			sStream = null;
		}
	}

	// ____________________________________________________________________________________
	public static String where()
	{
		return sWhere;
	}

	// ____________________________________________________________________________________
	public static synchronized void print(String string)
	{
		if(DEBUG.isOn())
			android.util.Log.i("NetHack", string);
		if(sStream == null)
			return;
		try
		{
			sStream.write((string + "\n").getBytes("UTF-8"));
			sStream.flush();
		}
		catch(Throwable t)
		{
		}
	}

	// ____________________________________________________________________________________
	public static void print(int i)
	{
		print(Integer.toString(i));
	}

	// ____________________________________________________________________________________
	public static void crash(Throwable e)
	{
		StringWriter sw = new StringWriter();
		e.printStackTrace(new PrintWriter(sw));
		print("CRASH: " + sw.toString());
	}
}
