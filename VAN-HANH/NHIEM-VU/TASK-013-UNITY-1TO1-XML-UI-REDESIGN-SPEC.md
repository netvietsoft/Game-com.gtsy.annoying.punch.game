# NHIỆM VỤ: Chuẩn hóa 100% Giao diện Gốc Unity 1:1 bằng Hệ thống XML, Bảng màu, 9-Slice & Asset Gốc phục vụ Designer Redesign
- **Mã nhiệm vụ**: `TASK-013-UNITY-1TO1-XML-UI-REDESIGN-SPEC`
- **Agent phụ trách**: **Agent 1 - ARCHITECT, Agent 3 - FRONTEND, Agent 11 - DESIGNER, Agent 12 - DOCUMENTATION**
- **Trạng thái**: `DONE`
- **Cổng Thiết kế (Design Gate)**: `APPROVED (100% Binary Unity Scene Hierarchy Parity)`
- **Cổng Kiểm toán Đối kháng (Agent 13)**: `VERIFIED_PASS`
- **Tệp bàn giao chính**:
  - [`CONVERT/DESIGNER_REDESIGN_GUIDE.md`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/DESIGNER_REDESIGN_GUIDE.md)
  - [`CONVERT/DESIGNER_REDESIGN_SPEC.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/DESIGNER_REDESIGN_SPEC.xml)
  - [`CONVERT/apps/android/app/src/main/res/xml/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/xml/ui_design_spec.xml)
  - [`CONVERT/apps/android/app/src/main/res/values/colors.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/colors.xml)
  - [`CONVERT/apps/android/app/src/main/res/values/dimens.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/dimens.xml)
  - [`CONVERT/apps/android/app/src/main/res/values/strings.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/values/strings.xml)
  - 11 file Layout XML trong [`CONVERT/apps/android/app/src/main/res/layout/`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/res/layout/)
  - [`CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/UiDesignSpecParser.kt`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/UiDesignSpecParser.kt)
  - [`CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/NextAiPunchApp.kt`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/android/app/src/main/java/global/nextai/punchgame/ui/NextAiPunchApp.kt)
  - [`CONVERT/apps/web/index.html`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/web/index.html) & [`CONVERT/apps/web/assets/data/ui_design_spec.xml`](file:///E:/Decompiler/GAME/of2/com.gtsy.annoying.punch.game%20-100M/CONVERT/apps/web/assets/data/ui_design_spec.xml)

## Tiêu chí Nghiệm thu (Acceptance Criteria)
1. Trích xuất 100% cây phân cấp UI nhị phân từ `level0` (`_Splash.unity`), `level1` (`MainLevel.unity`) và `resources.assets` (`FeatureUnlockPanel` + 101 `SpriteRenderer`).
2. Loại bỏ toàn bộ lỗi hiển thị "lem nhem" (bỏ `ui_Glass.png` thừa sau `ui_Score-Bar.png`, dùng đúng `ui_Hand_1.png` cho Tutorial Hand, dùng 9-slice `Circle_512_sa1_116.png` phủ màu `#50000000` cho thanh cuộn vũ khí, giữ nguyên khung 3D `566×436` của thẻ Shop kèm `ui_Slot-Frame.png` và `LowerBlurBar` `Yeah.png` `#D5347BC2`, phủ màu `#FF69D6FC` lên `Bg-Glow.png` và `Line-Color.png` trong `FeatureUnlockPanel`).
3. Chuẩn hóa 100% mã màu (`colors.xml`), kích thước (`dimens.xml`), chuỗi văn bản (`strings.xml`), bố cục (`res/layout/*.xml`) và đặc tả (`ui_design_spec.xml`) để Designer chỉ cần thay ảnh PNG hoặc sửa XML khi Redesign.
