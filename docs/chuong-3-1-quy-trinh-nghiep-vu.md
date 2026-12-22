# 3.1. MÔ HÌNH QUY TRÌNH NGHIỆP VỤ (BPMN)

## 3.1.1. Sơ đồ BPMN quy trình hiện tại (As-Is)

```mermaid
flowchart TD
    subgraph Lane1["Người dùng"]
        S1((Bắt đầu)) --> T1(Mở nhóm chat Zalo / Messenger)
        T1 --> T2(Tìm câu hỏi cũ thủ công)
        T2 --> G1{Tìm thấy?}
        G1 -- Có --> T3(Đọc phản hồi rời rạc)
        G1 -- Không --> T4(Đăng câu hỏi mới)
        T8(Tự kiểm tra lại nhóm chat thủ công) --> E1(((Kết thúc)))
        T3 --> E1
    end

    subgraph Lane2["Quản trị viên nhóm"]
        T4 --> T5(Đọc và kiểm duyệt thủ công)
        T5 --> G2{Vi phạm?}
        G2 -- Có --> T6(Xóa bài / nhắc nhở thủ công, không lưu vết)
        G2 -- Không --> T7(Để thành viên trả lời rời rạc, dễ trôi bài)
        T6 --> E1
        T7 --> T8
    end

    classDef startEnd fill:#fff,stroke:#111,stroke-width:2px
    classDef gateway fill:#fff8dc,stroke:#b8860b,stroke-width:2px
    classDef manual fill:#f8fafc,stroke:#475569,stroke-width:1.5px
    class S1,E1 startEnd
    class G1,G2 gateway
    class T1,T2,T3,T4,T5,T6,T7,T8 manual
```

**Hình 3.1.** Sơ đồ BPMN quy trình thảo luận hiện tại (As-Is)

---

## 3.1.2. Sơ đồ BPMN quy trình đề xuất với hệ thống Discuss (To-Be)

```mermaid
flowchart TD
    subgraph UserLane["Thành viên"]
        S2((Bắt đầu)) --> U1(Đăng nhập Local / Google)
        U2(Tìm kiếm / Chọn cộng đồng) --> G3{Nhóm riêng tư?}
        G3 -- Có --> U3(Gửi yêu cầu tham gia)
        G3 -- Không --> U4(Xem bảng tin & tạo bài / bình luận / chat 1-1)
        U4 --> G4{Có vi phạm?}
        G4 -- Có --> U5(Gửi báo cáo vi phạm)
        G4 -- Không --> E2(((Kết thúc)))
    end

    subgraph ModLane["Owner / Moderator / Admin"]
        U3 --> M1(Duyệt yêu cầu tham gia)
        M1 --> G5{Chấp thuận?}
        G5 -- Không --> E2
        U5 --> M2(Xem xét & quyết định xử lý báo cáo)
    end

    subgraph SysLane["Hệ thống DISCUSS (Tự động hóa)"]
        U1 --> A1("[Tự động] Xác thực OTP Redis / JWT & phân quyền RBAC")
        A1 --> U2
        G5 -- Có --> A2("[Tự động] Cấp quyền thành viên & báo WebSocket")
        A2 --> U4
        U4 --> A3("[Tự động] Kiểm tra định dạng & lưu ảnh MinIO")
        A3 --> A4("[Tự động] Ghi Outbox, đẩy WebSocket & tính Reputation")
        M2 --> A5("[Tự động] Cập nhật trạng thái nội dung & ghi Audit Log")
        A5 --> E2
    end

    classDef startEnd fill:#fff,stroke:#111,stroke-width:2px
    classDef gateway fill:#fff8dc,stroke:#b8860b,stroke-width:2px
    classDef manual fill:#f8fafc,stroke:#475569,stroke-width:1.5px
    classDef auto fill:#e0f2fe,stroke:#0284c7,stroke-width:2px
    class S2,E2 startEnd
    class G3,G4,G5 gateway
    class U1,U2,U3,U4,U5,M1,M2 manual
    class A1,A2,A3,A4,A5 auto
```

**Hình 3.2.** Sơ đồ BPMN quy trình thảo luận đề xuất trên hệ thống Discuss (To-Be)
