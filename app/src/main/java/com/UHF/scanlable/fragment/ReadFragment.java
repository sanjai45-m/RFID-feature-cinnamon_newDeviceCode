    package com.UHF.scanlable.fragment;

    import android.Manifest;
    import android.content.SharedPreferences;
    import android.content.pm.PackageManager;
    import android.os.Bundle;
    import android.os.Handler;
    import android.os.Message;
    import android.os.SystemClock;
    import android.preference.PreferenceManager;
    import android.util.Log;
    import android.view.KeyEvent;
    import android.view.LayoutInflater;
    import android.view.View;
    import android.view.View.OnClickListener;
    import android.view.ViewGroup;
    import android.widget.Button;
    import android.widget.TextView;
    import android.widget.Toast;

    import androidx.activity.result.ActivityResultLauncher;
    import androidx.activity.result.contract.ActivityResultContracts;
    import androidx.annotation.NonNull;
    import androidx.annotation.Nullable;
    import androidx.core.content.ContextCompat;
    import androidx.fragment.app.Fragment;
    import androidx.recyclerview.widget.DividerItemDecoration;
    import androidx.recyclerview.widget.LinearLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.UHF.scanlable.R;
    import com.UHF.scanlable.Reader;
    import com.UHF.scanlable.adapter.MyAdapter;
    import com.UHF.scanlable.utils.ExcelUtil;
    import com.UHF.scanlable.utils.HardwareTriggerListener;
    import com.rfid.InventoryTagMap;
    import com.rfid.trans.ReadTag;
    import com.rfid.trans.ReaderParameter;
    import com.rfid.trans.TagCallback;

    import java.text.SimpleDateFormat;
    import java.util.ArrayList;
    import java.util.Date;
    import java.util.Hashtable;
    import java.util.LinkedHashMap;
    import java.util.List;
    import java.util.Map;
    import java.util.TimeZone;
    import java.util.Timer;
    import java.util.TimerTask;

    public class ReadFragment extends Fragment implements OnClickListener, HardwareTriggerListener {

        private static final String TAG = "LJH";

        Button scan;
        RecyclerView listView;
        TextView txNum, txTime, txtCount, txtSpeed, txtEPCorTIDTitle;
        long beginTime = 0;
        private Timer timer;
        private MyAdapter myAdapter;
        private boolean isCanceled = true;
        private static final int SCAN_INTERVAL = 1000;
        private static final int MSG_UPDATE_LISTVIEW = 0;
        private static final int MSG_UPDATE_TIME = 1;
        private static final int MSG_UPDATE_ERROR = 2;
        private static final int MSG_UPDATE_STOP = 3;
        private boolean isReader = false;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        public boolean isStopThread = false;
        public static int ErrorCount;
        public static int ErrorCRC;
        public Map<String, Integer> dtIndexMap = new LinkedHashMap<String, Integer>();
        private List<InventoryTagMap> data = new ArrayList<>();
        private Runnable calcSpeedRunnable = null;
        private Handler calcSeepHandler = new Handler();
        private SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
        private int time = 0;
        private Map<String, Long> rateMap = new Hashtable<String, Long>();
        private static final String FRAGMENT_TAG = "ReadFragment";

        //TODO:2023-12-26
        int asciiNum;
        //TODO:END
        //TODO:2023-12-27
        ReaderParameter readerParameter;
        //TODO:end

        // Permission launcher
        private ActivityResultLauncher<String[]> storagePermissionLauncher;

        @Override
        public void onCreate(@Nullable Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            // Register permission launcher
            storagePermissionLauncher = registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean allGranted = true;
                        for (Boolean granted : result.values()) {
                            if (granted == null || !granted) {
                                allGranted = false;
                                break;
                            }
                        }
                        if (allGranted) {
                            performExportExcel();
                        } else {
                            Toast.makeText(requireContext(), "Storage permission denied. Cannot export.", Toast.LENGTH_SHORT).show();
                        }
                    }
            );
        }

        private Handler mHandler = new Handler() {
            @Override
            public void handleMessage(@NonNull Message msg) {
                super.handleMessage(msg);
                try {
                    switch (msg.what) {
                        case MSG_UPDATE_LISTVIEW:
                            data = Reader.rrlib.getInventoryTagMapList();
                            txNum.setText(String.valueOf(myAdapter.getItemCount()));
                            myAdapter.notifyData(data, dtIndexMap);
                            break;
                        case MSG_UPDATE_TIME:
                            txTime.post(() -> {
                                String toTime = secToTime(++time);
                                txTime.setText(toTime + " (s)");
                            });
                            long before = 0;
                            long after = 0;
                            Long afterValue = rateMap.get("after");
                            if (null != afterValue) {
                                before = afterValue;
                            }
                            long readCount = getReadCount(myAdapter.getData());
                            rateMap.put("after", readCount);
                            after = readCount;
                            if (after >= before) {
                                long rateValue = after - before;
                                txtSpeed.post(() -> txtSpeed.setText(rateValue + " (t/s)"));
                            }
                            break;
                        case MSG_UPDATE_ERROR:
                            break;
                        case MSG_UPDATE_STOP:
                            scan.setText(getString(R.string.btscan));
                            break;
                        default:
                            break;
                    }
                } catch (Exception ex) {
                    Log.e(TAG, "Handler error", ex);
                }
            }
        };

        final Handler handlerStop = new Handler() {
            @Override
            public void handleMessage(Message msg) {
                switch (msg.what) {
                    case 1:
                        calcSeepHandler.removeCallbacks(calcSpeedRunnable);
                        break;
                }
                super.handleMessage(msg);
            }
        };

        @Nullable
        @Override
        public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
            View view = inflater.inflate(R.layout.fragment_read, container, false);
            scan = view.findViewById(R.id.button_scan);
            scan.setOnClickListener(this);
            listView = view.findViewById(R.id.tag_real_list_view);
            data = new ArrayList<>();
            txNum = view.findViewById(R.id.tx_num);
            txTime = view.findViewById(R.id.tx_time);
            txtCount = view.findViewById(R.id.txt_errorcount);
            txtSpeed = view.findViewById(R.id.txt_speed);
            txtEPCorTIDTitle = view.findViewById(R.id.epc_text);

            LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
            layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            listView.setLayoutManager(layoutManager);
            listView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

            myAdapter = new MyAdapter(requireContext(), new ArrayList<>(data), dtIndexMap);
            listView.setAdapter(myAdapter);

            time = 0;
            return view;
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            // Make the root view of the fragment focusable and request focus
            // This allows the fragment to receive key events.
            view.setFocusableInTouchMode(true);
            view.requestFocus();
//            view.setOnKeyListener((v, keyCode, event) -> {
//                if (event.getAction() == KeyEvent.ACTION_DOWN) {
//                    // Call your existing onKeyDown logic
//                    ReadFragment.this.onKeyDown(keyCode, event);
//                }
//                return false; // Return false to allow other listeners to handle the event
//            });
        }

        @Override
        public void onResume() {
            super.onResume();
            if (Reader.rrlib != null) {
                readerParameter = Reader.rrlib.GetInventoryParameter();
                if (readerParameter.TidLen > 0) {
                    txtEPCorTIDTitle.setText("TID");
                    asciiNum = 0;
                } else {
                    txtEPCorTIDTitle.setText("EPC");
                }
            } else {
                txtEPCorTIDTitle.setText("EPC (RFID not connected)");
                asciiNum = 0;
            }
        }
        @Override
        public void onHardwareTriggerKeyDown(int keyCode) {
            // Same logic as before
            if (keyCode == 305 || keyCode == 619 || keyCode == 621) {
                readRfid();
            }
        }

        @Override
        public void onClick(View arg0) {
            if (arg0.getId() == R.id.button_scan) {
                readRfid();
            }
        }

        private void readRfid() {
            if (Reader.rrlib == null) {
                Toast.makeText(requireContext(), "RFID not connected", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!isReader) {
                try {
                    if (timer == null) {
                        if (isStopThread) return;
                        isStopThread = true;
                        Reader.rrlib.getInventoryTagMapList().clear();
                        Reader.rrlib.getInventoryTagResultList().clear();
                        dtIndexMap = new LinkedHashMap<>();
                        MsgCallback callback = new MsgCallback();
                        Reader.rrlib.SetCallBack(callback);
                        ErrorCount = 0;
                        ErrorCRC = 0;

                        if (Reader.rrlib.StartRead() == 0) {
                            isReader = true;
                            isCanceled = false;
                            rateMap = new Hashtable<>();
                            if (myAdapter != null) {
                                txNum.setText("0");
                                txTime.setText("0");
                                txtCount.setText("");
                                time = 0;
                                myAdapter.notifyDataSetChanged();
                                mHandler.removeMessages(MSG_UPDATE_LISTVIEW);
                                mHandler.sendEmptyMessage(MSG_UPDATE_LISTVIEW);
                            }
                            beginTime = System.currentTimeMillis();
                            timer = new Timer();
                            timer.schedule(new TimerTask() {
                                @Override
                                public void run() {
                                    mHandler.removeMessages(MSG_UPDATE_TIME);
                                    mHandler.sendEmptyMessage(MSG_UPDATE_TIME);
                                }
                            }, 0, SCAN_INTERVAL);
                            scan.setText(getString(R.string.btstop));
                        }
                    } else {
                        cancelScan();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "readRfid error", e);
                    cancelScan();
                }
            } else {
                cancelScan();
            }
        }

        public void cancelScan() {
            if (Reader.rrlib != null) {
                Reader.rrlib.StopRead();
            }
            isReader = false;
            if (timer != null) {
                timer.cancel();
                timer = null;
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                scan.setText(getString(R.string.btscan));
            }
        }
        /**
         * Public method to trigger Excel export (called from MainActivity)
         */
        public void exportExcel() {
            if (isReader) {
                Toast.makeText(requireContext(), getString(R.string.read_card_being), Toast.LENGTH_SHORT).show();
                return;
            }

            // On Android 6.0+, check permissions
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    storagePermissionLauncher.launch(new String[]{
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                    });
                    return;
                }
            }

            // Permission already granted (or on older Android)
            performExportExcel();
        }

        private void performExportExcel() {
            // Use app-specific external storage (no permission needed on Android 10+ with this path)
            String baseDir = requireContext().getExternalFilesDir(null).getAbsolutePath();
            String filePath = baseDir + "/excel_Tags/";
            String fileName = "Tag_" + dateFormat.format(new Date()) + ".xls";
            String[] title = {"EPC"};

            if (data.size() > 0) {
                ExcelUtil.initExcel(filePath, fileName, title, requireContext());
                ExcelUtil.writeObjListToExcel(getRecordData(data), filePath + fileName, this);
                Toast.makeText(requireContext(), "Export path: " + (filePath + fileName), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "No Data", Toast.LENGTH_SHORT).show();
            }
        }

        public ArrayList<ArrayList<String>> getRecordData(List<InventoryTagMap> infos) {
            ArrayList<ArrayList<String>> recordList = new ArrayList<>();
            for (InventoryTagMap info : infos) {
                ArrayList<String> beanList = new ArrayList<>();
                beanList.add(info.strEPC != null ? info.strEPC : "");
                recordList.add(beanList);
            }
            return recordList;
        }

        public void onKeyDown(int keyCode, KeyEvent event) {
            Log.e("TAG", "onKeyDown: " + keyCode);
            if (keyCode == 305 || keyCode == 619 || keyCode == 621) {
                readRfid();
            }
        }

        public class MsgCallback implements TagCallback {
            @Override
            public void tagCallback(ReadTag arg0) {
                if (arg0 != null) {
                    String epc = arg0.epcId.toUpperCase();

                    SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(requireContext());
                    int encodingFormat = preferences.getInt("selectedFormat", readerParameter.AsciiPtr);

                    if (encodingFormat == 1 && readerParameter.TidLen == 0) {
                        asciiNum = 1;
                    } else {
                        asciiNum = 0;
                    }

                    if (asciiNum == 1) {
                        epc = hexToAscii(epc);
                    }

                    Integer findIndex = dtIndexMap.get(epc);
                    Log.d(TAG, "tagCallback: findIndex -->" + findIndex);
                    if (findIndex == null) {
                        Reader.rrlib.beginSound(false);
                        dtIndexMap.put(epc, dtIndexMap.size());
                        InventoryTagMap m = new InventoryTagMap();
                        m.strEPC = epc;
                        m.antenna = arg0.antId;
                        m.strRSSI = String.valueOf(arg0.rssi);
                        m.nReadCount = 1;
                        Reader.rrlib.getInventoryTagMapList().add(m);
                    } else {
                        Reader.rrlib.beginSound(true);
                        InventoryTagMap m = Reader.rrlib.getInventoryTagMapList().get(findIndex);
                        m.antenna |= arg0.antId;
                        m.nReadCount++;
                        m.strRSSI = String.valueOf(arg0.rssi);
                    }
                } else {
                    Reader.rrlib.beginSound(false);
                }

                mHandler.removeMessages(MSG_UPDATE_LISTVIEW);
                mHandler.sendEmptyMessage(MSG_UPDATE_LISTVIEW);
            }

            @Override
            public int CRCErrorCallBack(int reason) {
                if (reason == 1) {
                    ErrorCRC += 1;
                }
                ErrorCount += 1;
                mHandler.removeMessages(MSG_UPDATE_ERROR);
                mHandler.sendEmptyMessage(MSG_UPDATE_ERROR);
                return 0;
            }

            @Override
            public void FinishCallBack() {
                isStopThread = false;
                mHandler.removeMessages(MSG_UPDATE_STOP);
                mHandler.sendEmptyMessage(MSG_UPDATE_STOP);
            }

            @Override
            public int tagCallbackFailed(int reason) {
                return 0;
            }
        }

        @Override
        public void setUserVisibleHint(boolean isVisibleToUser) {
            super.setUserVisibleHint(isVisibleToUser);
            if (!isVisibleToUser) {
                cancelScan();
            }
        }

        @Override
        public void onPause() {
            cancelScan();
            super.onPause();
        }

        public String secToTime(long time) {
            formatter.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
            time = time * 1000;
            String hms = formatter.format(time);
            return hms;
        }

        private long getReadCount(List<InventoryTagMap> tagInfoList) {
            long readCount = 0;
            for (InventoryTagMap info : tagInfoList) {
                readCount += info.nReadCount;
            }
            return readCount;
        }

        private static String hexToAscii(String hexStr) {
            StringBuilder output = new StringBuilder();
            for (int i = 0; i < hexStr.length(); i += 2) {
                String str = hexStr.substring(i, i + 2);
                output.append((char) Integer.parseInt(str, 16));
            }
            return output.toString();
        }

        public int transToASCII() {
            asciiNum = 1;
            return asciiNum;
        }
    }