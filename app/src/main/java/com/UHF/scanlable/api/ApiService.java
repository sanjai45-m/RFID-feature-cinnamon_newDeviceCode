package com.UHF.scanlable.api;


import com.UHF.scanlable.Pages.room.RoomResponse;
import com.UHF.scanlable.api.dashboard.AssetCountByAreaResponse;
import com.UHF.scanlable.api.dashboard.AssetCountResponse;
import com.UHF.scanlable.api.dashboard.RFIDScanResponse;
import com.UHF.scanlable.api.login.LoginRequest;
import com.UHF.scanlable.api.login.LoginResponse;
import com.UHF.scanlable.api.area.AreaID;
import com.UHF.scanlable.api.area.AreaResponse;
import com.UHF.scanlable.api.bulk.BulkTransferRequest;
import com.UHF.scanlable.api.bulk.BulkTransferResponse;
import com.UHF.scanlable.api.floor.FloorResponse;
import com.UHF.scanlable.api.rfid_tags.Rfidtags;
import com.UHF.scanlable.api.room.RoomListResponse;
import com.UHF.scanlable.api.room.RoomResponse2;
import com.UHF.scanlable.api.room.RoomResponseForFloorId;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @POST("HasTagMap/roomNo={rmnumber}")
    Call<MyResponse> postStrings(@Path("rmnumber") String areaNo,@Query("skip") boolean skip,@Body MyRequest request);

    @POST("HasTagMapForArea/areaNo={areaNo}")
    Call<MyResponse> postval(@Path("areaNo") String areaNo,@Query("skip") boolean skip, @Body MyRequest request);

    @POST("sendReport/id={id}")
    Call<ResponseBody> sendReport(@Path("id") int id);

    @POST("AssetBulkTransfer")
    Call<BulkTransferResponse> postbulktransfer(@Body BulkTransferRequest request);

    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @GET("RoomsByFloor/{floorId}")
    Call<RoomResponseForFloorId> getRoomForFloorId(@Path("floorId") int floorId);

    @GET("ValidateRoom/roomName={roomName}")
    Call<RoomResponse> validateRoom(@Path("roomName") String roomName);

    @GET("ValidateRoomNumber")
    Call<RoomResponse> validateRoomNumber(@Query("roomNumber") String roomNumber, @Query("floorId") int floorId);

    @GET("Room")
    Call<RoomResponse2> getRooms();

    @GET("Area")
    Call<AreaResponse> getAreas();

    @GET("Floor")
    Call<FloorResponse> getFloors();

    @GET("AreaMobile/GetFloor")
    Call<List<AreaID>> getFloor();

    @POST("PostRfidTags")
    Call<AssetTagResponse> postAssetTags(@Body Rfidtags assetTagRequest);

    @GET("GetRoomListInFloor/{floorId}")
    Call<List<RoomListResponse>> getRoomListInFloor(@Path("floorId") int floorId);

    @GET("GetAssetStatusCount")
    Call<AssetCountResponse> getAssetStatusCount();

    @GET("AssetMobile/totalAssets")
    Call<Integer> getTotalAssets();

    @GET("ReportMobile/getLatestRFIDScan")
    Call<List<RFIDScanResponse>> getLatestRFIDScan();

    @GET("AssetMobile/AssetCountByArea")
    Call<List<AssetCountByAreaResponse>> getAssetCountByArea();
}
