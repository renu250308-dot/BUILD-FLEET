package com.buildfleet.data.repository

import com.buildfleet.data.model.AppNotification
import com.buildfleet.data.model.Booking
import com.buildfleet.data.model.BookingStatus
import com.buildfleet.data.model.EarningsRecord
import com.buildfleet.data.model.Equipment
import com.buildfleet.data.model.EquipmentAvailability
import com.buildfleet.data.model.EquipmentCategory
import com.buildfleet.data.model.NotificationType
import com.buildfleet.data.model.OwnerInfo
import com.buildfleet.data.model.PaymentMethod
import com.buildfleet.data.model.ProgressLogEntry
import com.buildfleet.data.model.RentalProgress
import com.buildfleet.data.model.RentalRequest
import com.buildfleet.data.model.RequestStatus
import com.buildfleet.data.model.UiReview
import com.buildfleet.data.model.UserProfile
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.model.WorkProgressStatus

object SeedData {
    const val DEMO_CUSTOMER_ID = "cust_arjun"
    const val DEMO_OWNER_ID = "owner_balaji"

    val demoCustomer = UserProfile(
        id = DEMO_CUSTOMER_ID,
        fullName = "Arjun Mehta",
        email = "arjun.mehta@buildfleet.in",
        phone = "9840123456",
        activeRole = UserRole.CUSTOMER,
        companyName = "Mehta Infra Projects",
        savedLocations = listOf("Sriperumbudur", "Chennai", "Kanchipuram"),
        notificationsEnabled = true,
        isDemoAccount = true
    )

    val demoOwner = UserProfile(
        id = DEMO_OWNER_ID,
        fullName = "Sree Balaji Earthworks",
        email = "ops@balajiearthworks.in",
        phone = "9841223344",
        activeRole = UserRole.OWNER,
        companyName = "Sree Balaji Earthworks Pvt Ltd",
        savedLocations = listOf("Sriperumbudur", "Chennai", "Hoskote"),
        notificationsEnabled = true,
        isDemoAccount = true
    )

    val owners = listOf(
        OwnerInfo(
            id = DEMO_OWNER_ID,
            businessName = "Sree Balaji Earthworks",
            ownerName = "Karthikeyan S.",
            location = "Sriperumbudur",
            rating = 4.9,
            completedJobs = 186,
            verified = true,
            phone = "+91 98412 23344",
            responseTime = "Replies in 10 mins"
        ),
        OwnerInfo(
            id = "owner_murugan",
            businessName = "Murugan Heavy Cranes",
            ownerName = "Murugan R.",
            location = "Chennai",
            rating = 4.7,
            completedJobs = 124,
            verified = true,
            phone = "+91 98409 55112",
            responseTime = "Replies in 20 mins"
        ),
        OwnerInfo(
            id = "owner_deccan",
            businessName = "Deccan Fleet Logistics",
            ownerName = "Prakash Rao",
            location = "Whitefield",
            rating = 4.8,
            completedJobs = 210,
            verified = true,
            phone = "+91 99001 44556",
            responseTime = "Replies in 15 mins"
        ),
        OwnerInfo(
            id = "owner_kaveri",
            businessName = "Kaveri Infra Rentals",
            ownerName = "Senthil Kumar",
            location = "Hoskote",
            rating = 4.6,
            completedJobs = 94,
            verified = true,
            phone = "+91 97410 88221",
            responseTime = "Replies in 30 mins"
        )
    )

    val equipmentList = listOf(
        Equipment(
            id = "EQ-101",
            ownerId = DEMO_OWNER_ID,
            ownerName = "Sree Balaji Earthworks",
            ownerVerified = true,
            name = "JCB 3DX Backhoe Loader",
            brand = "JCB",
            model = "3DX EcoXcellence",
            category = EquipmentCategory.JCB,
            manufacturingYear = 2023,
            registrationNumber = "TN-21-BX-4520",
            location = "Sriperumbudur",
            distanceKm = 4.2,
            dailyRateInr = 4800,
            operatingWeight = "7.46 Tonnes",
            bucketCapacity = "1.1 m³ Loader / 0.24 m³ Backhoe",
            operatorAvailable = true,
            operatorChargePerDayInr = 800,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.9,
            reviewCount = 64,
            description = "Well-maintained JCB 3DX ideal for foundation digging, trenching, road widening, and plot clearing across Sriperumbudur industrial parks.",
            conditions = listOf("Fuel excluded (site supply)", "8-hour standard shift", "Valid site access required", "Security deposit waived for verified accounts"),
            imageKeys = listOf("jcb", "excavator", "bulldozer"),
            recommendedScore = 98
        ),
        Equipment(
            id = "EQ-102",
            ownerId = DEMO_OWNER_ID,
            ownerName = "Sree Balaji Earthworks",
            ownerVerified = true,
            name = "CAT 320D Hydraulic Excavator",
            brand = "Caterpillar",
            model = "320D3 GC",
            category = EquipmentCategory.EXCAVATOR,
            manufacturingYear = 2022,
            registrationNumber = "TN-21-EX-7781",
            location = "Sriperumbudur",
            distanceKm = 6.5,
            dailyRateInr = 11500,
            operatingWeight = "20.2 Tonnes",
            bucketCapacity = "1.2 m³ Heavy Duty",
            operatorAvailable = true,
            operatorChargePerDayInr = 1200,
            availability = EquipmentAvailability.ON_RENT,
            rating = 4.8,
            reviewCount = 41,
            description = "High-output 20T crawler excavator suited for deep basement excavation, quarry loading, and large commercial earthmoving.",
            conditions = listOf("Low-bed trailer delivery billed separately", "Minimum 2-day rental", "Operator shift capped at 8 hours/day"),
            imageKeys = listOf("excavator", "jcb"),
            recommendedScore = 95
        ),
        Equipment(
            id = "EQ-103",
            ownerId = DEMO_OWNER_ID,
            ownerName = "Sree Balaji Earthworks",
            ownerVerified = true,
            name = "Tata Prima 2830.K Tipper",
            brand = "Tata Motors",
            model = "Prima 2830.K",
            category = EquipmentCategory.TIPPER_TRUCK,
            manufacturingYear = 2024,
            registrationNumber = "TN-19-TR-3094",
            location = "Chennai",
            distanceKm = 12.4,
            dailyRateInr = 6500,
            operatingWeight = "28 Tonnes GVW",
            bucketCapacity = "16 m³ Box Body",
            operatorAvailable = true,
            operatorChargePerDayInr = 900,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.7,
            reviewCount = 38,
            description = "Heavy-duty multi-axle tipper truck built for rapid transport of gravel, blue metal, soil, and construction debris.",
            conditions = listOf("Toll and weighbridge charges actuals", "GPS-enabled demo telemetry", "Driver included on full-day shift"),
            imageKeys = listOf("tipper", "lorry"),
            recommendedScore = 91
        ),
        Equipment(
            id = "EQ-104",
            ownerId = "owner_murugan",
            ownerName = "Murugan Heavy Cranes",
            ownerVerified = true,
            name = "ACE 14XW Mobile Crane",
            brand = "ACE",
            model = "14XW Pick & Carry",
            category = EquipmentCategory.CRANE,
            manufacturingYear = 2023,
            registrationNumber = "TN-04-CR-8812",
            location = "Chennai",
            distanceKm = 9.1,
            dailyRateInr = 9200,
            operatingWeight = "14 Tonnes Capacity",
            bucketCapacity = "15.2 m Boom Reach",
            operatorAvailable = true,
            operatorChargePerDayInr = 1100,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.8,
            reviewCount = 52,
            description = "Precision hydraulic pick-and-carry crane for steel truss erection, precast slab lifting, and factory machinery shifting.",
            conditions = listOf("Load chart compliance mandatory", "Rigger available on request", "Night shift available with prior notice"),
            imageKeys = listOf("crane", "lorry"),
            recommendedScore = 93
        ),
        Equipment(
            id = "EQ-105",
            ownerId = "owner_deccan",
            ownerName = "Deccan Fleet Logistics",
            ownerVerified = true,
            name = "Komatsu D65EX Bulldozer",
            brand = "Komatsu",
            model = "D65EX-16",
            category = EquipmentCategory.BULLDOZER,
            manufacturingYear = 2021,
            registrationNumber = "KA-53-BD-2204",
            location = "Whitefield",
            distanceKm = 18.0,
            dailyRateInr = 14800,
            operatingWeight = "19.8 Tonnes",
            bucketCapacity = "3.9 m³ Straight Tilt Blade",
            operatorAvailable = true,
            operatorChargePerDayInr = 1400,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.9,
            reviewCount = 29,
            description = "Heavy crawler dozer for precision grading, highway embankment shaping, and large industrial layout clearing.",
            conditions = listOf("Minimum 3-day booking", "Site leveling survey advised", "24x7 breakdown backup"),
            imageKeys = listOf("bulldozer", "excavator"),
            recommendedScore = 90
        ),
        Equipment(
            id = "EQ-106",
            ownerId = "owner_deccan",
            ownerName = "Deccan Fleet Logistics",
            ownerVerified = true,
            name = "Ashok Leyland 2820 Flatbed Lorry",
            brand = "Ashok Leyland",
            model = "AVTR 2820",
            category = EquipmentCategory.LORRY,
            manufacturingYear = 2023,
            registrationNumber = "KA-01-LR-6140",
            location = "Bengaluru",
            distanceKm = 14.3,
            dailyRateInr = 5600,
            operatingWeight = "28 Tonnes Payload Class",
            bucketCapacity = "24 ft Flatbed Deck",
            operatorAvailable = true,
            operatorChargePerDayInr = 850,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.6,
            reviewCount = 47,
            description = "Long-deck commercial flatbed lorry ideal for moving rebar bundles, shuttering plates, pipes, and precast blocks.",
            conditions = listOf("Loading/unloading by site team", "Interstate permit available", "Tarpaulin cover included"),
            imageKeys = listOf("lorry", "tipper"),
            recommendedScore = 88
        ),
        Equipment(
            id = "EQ-107",
            ownerId = "owner_kaveri",
            ownerName = "Kaveri Infra Rentals",
            ownerVerified = true,
            name = "Hamm 311 Vibratory Road Roller",
            brand = "Hamm",
            model = "311 Soil Compactor",
            category = EquipmentCategory.ROAD_ROLLER,
            manufacturingYear = 2022,
            registrationNumber = "KA-53-RR-9018",
            location = "Hoskote",
            distanceKm = 15.6,
            dailyRateInr = 7900,
            operatingWeight = "11.2 Tonnes",
            bucketCapacity = "2.14 m Drum Width",
            operatorAvailable = true,
            operatorChargePerDayInr = 1000,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.7,
            reviewCount = 23,
            description = "High-amplitude soil and sub-base vibratory compactor delivering uniform density for warehouse yards and approach roads.",
            conditions = listOf("Diesel billed per usage", "Operator certified", "Transport arranged from Hoskote yard"),
            imageKeys = listOf("road_roller", "bulldozer"),
            recommendedScore = 85
        ),
        Equipment(
            id = "EQ-108",
            ownerId = DEMO_OWNER_ID,
            ownerName = "Sree Balaji Earthworks",
            ownerVerified = true,
            name = "Mahindra Arjun 605 Utility Tractor",
            brand = "Mahindra",
            model = "Arjun Novo 605 DI",
            category = EquipmentCategory.TRACTOR,
            manufacturingYear = 2023,
            registrationNumber = "TN-21-TC-1158",
            location = "Kanchipuram",
            distanceKm = 8.8,
            dailyRateInr = 2600,
            operatingWeight = "57 HP Heavy Utility",
            bucketCapacity = "5 Tonne Hydraulic Trailer",
            operatorAvailable = true,
            operatorChargePerDayInr = 600,
            availability = EquipmentAvailability.MAINTENANCE,
            rating = 4.6,
            reviewCount = 34,
            description = "Versatile construction tractor with hydraulic tipping trailer for short-haul sand, brick, and site debris movement.",
            conditions = listOf("Undergoing scheduled hydraulic check", "Local Kanchipuram trips preferred"),
            imageKeys = listOf("tractor", "tipper"),
            recommendedScore = 81
        ),
        Equipment(
            id = "EQ-109",
            ownerId = "owner_kaveri",
            ownerName = "Kaveri Infra Rentals",
            ownerVerified = true,
            name = "Hitachi ZX210LC Excavator",
            brand = "Tata Hitachi",
            model = "Zaxis 210LC",
            category = EquipmentCategory.EXCAVATOR,
            manufacturingYear = 2024,
            registrationNumber = "KA-03-EX-4420",
            location = "Bengaluru",
            distanceKm = 11.2,
            dailyRateInr = 12400,
            operatingWeight = "21.5 Tonnes",
            bucketCapacity = "1.0 m³ Rock Bucket",
            operatorAvailable = true,
            operatorChargePerDayInr = 1200,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.9,
            reviewCount = 31,
            description = "Fuel-efficient rock-spec crawler excavator for hard-soil trenching, pipeline excavation, and commercial site prep.",
            conditions = listOf("Fuel excluded", "2-day minimum", "Breaker attachment available at extra cost"),
            imageKeys = listOf("excavator", "jcb"),
            recommendedScore = 94
        ),
        Equipment(
            id = "EQ-110",
            ownerId = "owner_murugan",
            ownerName = "Murugan Heavy Cranes",
            ownerVerified = true,
            name = "JCB 3DX Super Eco",
            brand = "JCB",
            model = "3DX Super",
            category = EquipmentCategory.JCB,
            manufacturingYear = 2022,
            registrationNumber = "TN-22-JC-5591",
            location = "Kanchipuram",
            distanceKm = 7.4,
            dailyRateInr = 4500,
            operatingWeight = "7.5 Tonnes",
            bucketCapacity = "1.1 m³ Loader Bucket",
            operatorAvailable = false,
            operatorChargePerDayInr = 0,
            availability = EquipmentAvailability.AVAILABLE,
            rating = 4.5,
            reviewCount = 19,
            description = "Reliable backhoe loader available for self-operated contractor crews across Kanchipuram and Oragadam.",
            conditions = listOf("Licensed operator required from customer", "Daily inspection log mandatory"),
            imageKeys = listOf("jcb", "bulldozer"),
            recommendedScore = 84
        )
    )

    val initialBookings = listOf(
        Booking(
            id = "BF-9021",
            equipmentId = "EQ-101",
            equipmentName = "JCB 3DX Backhoe Loader",
            equipmentCategory = EquipmentCategory.JCB,
            equipmentImageKey = "jcb",
            ownerId = DEMO_OWNER_ID,
            ownerName = "Sree Balaji Earthworks",
            customerId = DEMO_CUSTOMER_ID,
            customerName = "Arjun Mehta",
            location = "Sriperumbudur",
            worksiteAddress = "Plot 14B, SIPCOT Industrial Park, Sriperumbudur",
            startDate = "29 Dec 2026",
            endDate = "31 Dec 2026",
            days = 2,
            operatorIncluded = true,
            dailyRateInr = 4800,
            operatorCostInr = 1600,
            deliveryChargeInr = 976,
            taxInr = 2192,
            totalAmountInr = 14368,
            paymentMethod = PaymentMethod.UPI,
            instructions = "Call site supervisor Ramesh 30 mins before arrival.",
            status = BookingStatus.ON_THE_WAY,
            trackingStep = 3,
            createdAtMillis = 1798500000000L
        ),
        Booking(
            id = "BF-8940",
            equipmentId = "EQ-103",
            equipmentName = "Tata Prima 2830.K Tipper",
            equipmentCategory = EquipmentCategory.TIPPER_TRUCK,
            equipmentImageKey = "tipper",
            ownerId = DEMO_OWNER_ID,
            ownerName = "Sree Balaji Earthworks",
            customerId = DEMO_CUSTOMER_ID,
            customerName = "Arjun Mehta",
            location = "Chennai",
            worksiteAddress = "OMR Phase 2 Logistics Yard, Chennai",
            startDate = "18 Dec 2026",
            endDate = "20 Dec 2026",
            days = 2,
            operatorIncluded = true,
            dailyRateInr = 6500,
            operatorCostInr = 1800,
            deliveryChargeInr = 1123,
            taxInr = 2866,
            totalAmountInr = 18789,
            paymentMethod = PaymentMethod.NET_BANKING,
            instructions = "Gate 3 entry for tippers.",
            status = BookingStatus.COMPLETED,
            trackingStep = 6,
            createdAtMillis = 1797500000000L
        ),
        Booking(
            id = "BF-8812",
            equipmentId = "EQ-104",
            equipmentName = "ACE 14XW Mobile Crane",
            equipmentCategory = EquipmentCategory.CRANE,
            equipmentImageKey = "crane",
            ownerId = "owner_murugan",
            ownerName = "Murugan Heavy Cranes",
            customerId = DEMO_CUSTOMER_ID,
            customerName = "Arjun Mehta",
            location = "Chennai",
            worksiteAddress = "Guindy Metro Corridor Yard",
            startDate = "10 Dec 2026",
            endDate = "11 Dec 2026",
            days = 1,
            operatorIncluded = true,
            dailyRateInr = 9200,
            operatorCostInr = 1100,
            deliveryChargeInr = 1964,
            taxInr = 2208,
            totalAmountInr = 14472,
            paymentMethod = PaymentMethod.CREDIT_CARD,
            instructions = "Cancelled due to municipal permit reschedule.",
            status = BookingStatus.CANCELLED,
            trackingStep = 1,
            createdAtMillis = 1796800000000L
        )
    )

    val initialRequests = listOf(
        RentalRequest(
            id = "REQ-401",
            equipmentId = "EQ-101",
            equipmentName = "JCB 3DX Backhoe Loader",
            customerName = "Arjun Mehta",
            worksite = "SIPCOT Phase 2, Sriperumbudur",
            startDate = "02 Jan 2027",
            endDate = "04 Jan 2027",
            days = 2,
            estimatedEarningsInr = 11200,
            operatorRequired = true,
            status = RequestStatus.NEW,
            notes = "Foundation trenching for warehouse shed."
        ),
        RentalRequest(
            id = "REQ-402",
            equipmentId = "EQ-103",
            equipmentName = "Tata Prima 2830.K Tipper",
            customerName = "Vignesh Builders",
            worksite = "Ambattur Industrial Estate, Chennai",
            startDate = "03 Jan 2027",
            endDate = "06 Jan 2027",
            days = 3,
            estimatedEarningsInr = 22200,
            operatorRequired = true,
            status = RequestStatus.NEW,
            notes = "Soil removal — 6 trips per day expected."
        ),
        RentalRequest(
            id = "REQ-395",
            equipmentId = "EQ-102",
            equipmentName = "CAT 320D Hydraulic Excavator",
            customerName = "Kovai Infra Corp",
            worksite = "Oragadam Auto Hub",
            startDate = "27 Dec 2026",
            endDate = "30 Dec 2026",
            days = 3,
            estimatedEarningsInr = 38100,
            operatorRequired = true,
            status = RequestStatus.ACCEPTED,
            notes = "Active basement excavation shift."
        ),
        RentalRequest(
            id = "REQ-388",
            equipmentId = "EQ-108",
            equipmentName = "Mahindra Arjun 605 Utility Tractor",
            customerName = "Surya Estates",
            worksite = "Walajabad, Kanchipuram",
            startDate = "22 Dec 2026",
            endDate = "23 Dec 2026",
            days = 1,
            estimatedEarningsInr = 3200,
            operatorRequired = false,
            status = RequestStatus.DECLINED,
            notes = "Scheduled maintenance overlap."
        )
    )

    val initialProgress = listOf(
        RentalProgress(
            id = "PRG-501",
            jobTitle = "Oragadam Basement Excavation",
            equipmentId = "EQ-102",
            equipmentName = "CAT 320D Hydraulic Excavator",
            worksiteAddress = "Block C, Oragadam Auto Hub, Sriperumbudur",
            startTime = "08:00 AM",
            endTime = "05:00 PM",
            totalWorkingHours = 6.5,
            status = WorkProgressStatus.STARTED,
            operatorNotes = "North trench reached 2.8m depth; soil haul tipper synced.",
            history = listOf(
                ProgressLogEntry("08:00 AM", "Operator reached site and completed safety check.", 0.0),
                ProgressLogEntry("11:30 AM", "Completed Phase 1 top-soil clearing.", 3.5),
                ProgressLogEntry("02:30 PM", "Excavation ongoing on east retaining wall.", 3.0)
            )
        ),
        RentalProgress(
            id = "PRG-502",
            jobTitle = "SIPCOT Foundation Trenching",
            equipmentId = "EQ-101",
            equipmentName = "JCB 3DX Backhoe Loader",
            worksiteAddress = "Plot 14B, SIPCOT Industrial Park, Sriperumbudur",
            startTime = "09:00 AM",
            endTime = "05:30 PM",
            totalWorkingHours = 0.0,
            status = WorkProgressStatus.SCHEDULED,
            operatorNotes = "Pre-dispatch inspection completed. Ready for site handover.",
            history = listOf(
                ProgressLogEntry("07:45 AM", "Vehicle fueled and checked at yard.", 0.0)
            )
        )
    )

    val initialEarnings = listOf(
        EarningsRecord("ER-1", "BF-8940", "Tata Prima 2830.K Tipper", "Arjun Mehta", "20 Dec 2026", 18789, true, "THIS_MONTH"),
        EarningsRecord("ER-2", "BF-8962", "CAT 320D Excavator", "Kovai Infra Corp", "24 Dec 2026", 38100, true, "THIS_MONTH"),
        EarningsRecord("ER-3", "BF-8990", "JCB 3DX Backhoe Loader", "Apex Warehouse", "27 Dec 2026", 14800, false, "THIS_MONTH"),
        EarningsRecord("ER-4", "BF-9021", "JCB 3DX Backhoe Loader", "Arjun Mehta", "29 Dec 2026", 14368, false, "THIS_MONTH"),
        EarningsRecord("ER-5", "BF-8611", "CAT 320D Excavator", "Metro Grid Ltd", "19 Nov 2026", 46200, true, "LAST_MONTH"),
        EarningsRecord("ER-6", "BF-8542", "Tata Prima 2830.K Tipper", "Sri Murugan Infra", "12 Nov 2026", 24600, true, "LAST_MONTH"),
        EarningsRecord("ER-7", "BF-8490", "JCB 3DX Backhoe Loader", "Vignesh Builders", "04 Nov 2026", 19200, true, "LAST_MONTH")
    )

    val initialNotifications = listOf(
        AppNotification(
            id = "N-1",
            title = "Vehicle on the way",
            message = "JCB 3DX Backhoe Loader (BF-9021) is 12 mins from SIPCOT Industrial Park.",
            timestampLabel = "10m ago",
            type = NotificationType.VEHICLE_DISPATCHED,
            isRead = false,
            targetRoute = "customer_bookings",
            forRole = UserRole.CUSTOMER
        ),
        AppNotification(
            id = "N-2",
            title = "AI recommendation ready",
            message = "3 verified JCB loaders available in Sriperumbudur under ₹5,000/day.",
            timestampLabel = "1h ago",
            type = NotificationType.AI_RECOMMENDATION,
            isRead = false,
            targetRoute = "ai_assistant",
            forRole = UserRole.CUSTOMER
        ),
        AppNotification(
            id = "N-3",
            title = "New rental request",
            message = "Arjun Mehta requested JCB 3DX Backhoe Loader for 2 days (₹11,200 est.).",
            timestampLabel = "25m ago",
            type = NotificationType.NEW_RENTAL_REQUEST,
            isRead = false,
            targetRoute = "rental_requests",
            forRole = UserRole.OWNER
        ),
        AppNotification(
            id = "N-4",
            title = "Payment received",
            message = "₹38,100 payout settled for CAT 320D Excavator (BF-8962).",
            timestampLabel = "3h ago",
            type = NotificationType.PAYMENT_RECEIVED,
            isRead = false,
            targetRoute = "owner_earnings",
            forRole = UserRole.OWNER
        ),
        AppNotification(
            id = "N-5",
            title = "Booking confirmed",
            message = "Booking BF-9021 confirmed with Sree Balaji Earthworks.",
            timestampLabel = "Yesterday",
            type = NotificationType.BOOKING_CONFIRMED,
            isRead = true,
            targetRoute = "customer_bookings",
            forRole = UserRole.CUSTOMER
        )
    )

    val reviews = listOf(
        UiReview("RV-1", "EQ-101", "Ramesh Kannan", 5, "Punctual operator and machine was in top condition. Completed foundation work half a day early.", "21 Dec 2026"),
        UiReview("RV-2", "EQ-101", "Praveen S.", 5, "Transparent billing and quick support from Sree Balaji Earthworks.", "11 Dec 2026"),
        UiReview("RV-3", "EQ-102", "Kovai Infra Corp", 5, "Strong hydraulic performance for hard soil excavation.", "15 Dec 2026"),
        UiReview("RV-4", "EQ-104", "Deepak Nair", 4, "Smooth crane lifting service. Minor delay at morning gate check.", "09 Dec 2026")
    )
}
