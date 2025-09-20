# 🚀 Pagination Library - Paging 3-like Implementation

A comprehensive pagination library for Android that provides a **Paging 3-like experience** with everything handled internally. Built with **SOLID principles** and **design patterns** for production-ready use.

## 📚 **Overview**

This library provides automatic pagination with:
- ✅ **Automatic caching** with LRU eviction
- ✅ **Room database compatibility** (LIMIT-OFFSET pagination)
- ✅ **Server API compatibility** (PAGE-BASED pagination)
- ✅ **Social media compatibility** (KEYSET pagination)
- ✅ **Google API compatibility** (CURSOR-BASED pagination)
- ✅ **Automatic scroll detection** and loading
- ✅ **Error handling** and retry mechanisms
- ✅ **Cache statistics** and monitoring

## 🏗️ **High-Level Design (HLD)**

```mermaid
graph TB
    subgraph "UI Layer"
        A[RecyclerView] --> B[PagingDataAdapter]
        B --> C[Paging3LikeLibrary]
    end
    
    subgraph "Core Layer"
        C --> D[PagingManager]
        D --> E[PagingSource]
        D --> F[CacheManager]
    end
    
    subgraph "Strategy Layer"
        E --> G[LimitOffsetPagingSource]
        E --> H[PageBasedPagingSource]
        E --> I[KeysetPagingSource]
        E --> J[CursorBasedPagingSource]
    end
    
    subgraph "Cache Layer"
        F --> K[LRUCacheManager]
        F --> L[AdvancedCacheManager]
        K --> M[CacheManagerFactory]
        L --> M
    end
    
    subgraph "Data Sources"
        G --> N[Room Database]
        H --> O[Server API]
        I --> P[Social Media API]
        J --> Q[Google API]
    end
    
    subgraph "Contracts"
        R[PagingData] --> B
        S[LoadResult] --> E
        T[LoadStates] --> B
        U[CacheInfo] --> F
    end
    
    style A fill:#e1f5fe
    style B fill:#e8f5e8
    style C fill:#fff3e0
    style D fill:#f3e5f5
    style E fill:#e0f2f1
    style F fill:#fce4ec
    style G fill:#e3f2fd
    style H fill:#e3f2fd
    style I fill:#e3f2fd
    style J fill:#e3f2fd
```

### **Architecture Components:**

#### **1. UI Layer**
- **RecyclerView**: Android's RecyclerView for displaying data
- **PagingDataAdapter**: Custom adapter extending ListAdapter
- **Paging3LikeLibrary**: Main entry point with facade pattern

#### **2. Core Layer**
- **PagingManager**: Manages pagination operations and state
- **PagingSource**: Abstract interface for data loading
- **CacheManager**: Interface for cache management

#### **3. Strategy Layer**
- **LimitOffsetPagingSource**: Room database pagination
- **PageBasedPagingSource**: Server API pagination
- **KeysetPagingSource**: Social media pagination
- **CursorBasedPagingSource**: Google API pagination

#### **4. Cache Layer**
- **LRUCacheManager**: Least Recently Used cache implementation
- **AdvancedCacheManager**: Multiple eviction strategies
- **CacheManagerFactory**: Factory for creating cache managers

#### **5. Data Sources**
- **Room Database**: Local SQLite database
- **Server API**: REST API endpoints
- **Social Media API**: Real-time data feeds
- **Google API**: Google services integration

#### **6. Contracts**
- **PagingData**: Immutable data container
- **LoadResult**: Result of load operations
- **LoadStates**: Loading state management
- **CacheInfo**: Cache statistics and monitoring

## 🎯 **Key Features**

### **1. Everything Handled Internally**
- **Caching**: Automatic LRU cache with 5-minute TTL
- **Eviction**: Automatic cache eviction when full
- **Loading**: Automatic data loading on scroll
- **Error Handling**: Automatic error handling and retry
- **Memory Management**: Automatic memory management

### **2. Paging 3-like API**
- **PagingData**: Similar to Paging 3's PagingData
- **PagingDataAdapter**: Similar to Paging 3's PagingDataAdapter
- **PagingSource**: Similar to Paging 3's PagingSource
- **PagingManager**: Similar to Paging 3's PagingManager

### **3. Multiple Data Sources**
- **Room Database**: `setupForRoom()` - LIMIT-OFFSET pagination
- **Server API**: `setupForServer()` - PAGE-BASED pagination
- **Social Media**: `setupForSocialMedia()` - KEYSET pagination
- **Google API**: `setupForGoogleApi()` - CURSOR-BASED pagination

## 🏗️ **Architecture**

### **SOLID Principles Applied**
- **Single Responsibility**: Each class has one responsibility
- **Open/Closed**: Open for extension, closed for modification
- **Liskov Substitution**: Substitutable implementations
- **Interface Segregation**: Focused interfaces
- **Dependency Inversion**: Depends on abstractions

### **Design Patterns Applied**
- **Strategy Pattern**: Different pagination strategies
- **Factory Pattern**: Creates pagination managers
- **Builder Pattern**: For complex object construction
- **Observer Pattern**: Handles lifecycle events
- **Facade Pattern**: Provides simple interface
- **Template Method Pattern**: Defines algorithm structure

### **Package Structure**
```
pagination-library/
├── core/
│   ├── contracts/          # Core interfaces and contracts
│   │   ├── PagingSource.kt
│   │   ├── PagingData.kt
│   │   ├── PagingDataAdapter.kt
│   │   ├── LoadResult.kt
│   │   ├── LoadState.kt
│   │   ├── LoadStates.kt
│   │   ├── CacheInfo.kt
│   │   ├── PaginationStrategy.kt
│   │   ├── PagingDataBuilder.kt
│   │   ├── SimpleDiffCallback.kt
│   │   └── IdBasedDiffCallback.kt
│   ├── cache/              # Cache management
│   │   ├── CacheManager.kt
│   │   ├── LRUCacheManager.kt
│   │   ├── AdvancedCacheManager.kt
│   │   ├── EvictionStrategy.kt
│   │   └── CacheManagerFactory.kt
│   ├── strategies/         # Pagination strategies
│   │   ├── PaginationStrategyFactory.kt
│   │   ├── LimitOffsetPagingSource.kt
│   │   ├── PageBasedPagingSource.kt
│   │   ├── KeysetPagingSource.kt
│   │   ├── CursorBasedPagingSource.kt
│   │   └── ResponseModels.kt
│   └── manager/            # Core pagination manager
│       └── PagingManager.kt
└── ui/                     # UI integration
    └── Paging3LikeLibrary.kt
```

## 🚀 **Usage Examples**

### **Room Database (ONE LINE!)**
```kotlin
recyclerView.setupPaginationForRoom(
    adapter = userAdapter,
    lifecycleOwner = this,
    loadFromRoom = { offset, limit -> userDao.getUsers(offset, limit) },
    getTotalCount = { userDao.getUserCount() }
)
```

### **Server API (ONE LINE!)**
```kotlin
recyclerView.setupPaginationForServer(
    adapter = userAdapter,
    lifecycleOwner = this,
    loadFromServer = { page, size -> userApiService.getUsers(page, size) }
)
```

### **Social Media (ONE LINE!)**
```kotlin
recyclerView.setupPaginationForSocialMedia(
    adapter = postAdapter,
    lifecycleOwner = this,
    loadFromSocialMedia = { cursor, limit -> socialMediaApiService.getFeed(cursor, limit) }
)
```

### **Google API (ONE LINE!)**
```kotlin
recyclerView.setupPaginationForGoogleApi(
    adapter = emailAdapter,
    lifecycleOwner = this,
    loadFromGoogleApi = { cursor, limit -> gmailApiService.getMessages(cursor, limit) }
)
```

## 🔧 **Advanced Usage**

### **Accessing PagingManager for Advanced Control**
```kotlin
val pagingManager = recyclerView.setupPaginationForRoom(
    adapter = userAdapter,
    lifecycleOwner = this,
    loadFromRoom = { offset, limit -> userDao.getUsers(offset, limit) },
    getTotalCount = { userDao.getUserCount() }
)

// Advanced control
pagingManager.refresh() // Refresh data
pagingManager.clearCache() // Clear cache
val cacheStats = pagingManager.getCacheStats() // Get cache statistics
val loadStates = pagingManager.getLoadStates() // Get load states
```

### **Monitoring Cache Performance**
```kotlin
// Get cache statistics
val cacheInfo = pagingManager.getCacheStats()
println("Cache Hit Rate: ${cacheInfo.hitRate}")
println("Cache Miss Rate: ${cacheInfo.missRate}")
println("Cache Evictions: ${cacheInfo.evictions}")
println("Cache Utilization: ${cacheInfo.utilization}")
```

### **Handling Load States**
```kotlin
// Check if loading
if (pagingManager.getLoadStates().isLoading()) {
    // Show loading indicator
}

// Check if error
if (pagingManager.getLoadStates().hasError()) {
    // Show error message
}
```

## 📊 **Pagination Strategies**

### **1. LIMIT-OFFSET Pagination**
- **Use case**: Room database, simple APIs
- **How it works**: `SELECT * FROM users LIMIT 20 OFFSET 40`
- **Best for**: Local data storage, admin dashboards

### **2. PAGE-BASED Pagination**
- **Use case**: REST APIs, web applications
- **How it works**: `GET /api/users?page=2&size=20`
- **Best for**: Web applications, documentation

### **3. KEYSET Pagination**
- **Use case**: Social media, real-time apps
- **How it works**: `GET /api/users?cursor=12345&limit=20`
- **Best for**: Real-time data, high performance

### **4. CURSOR-BASED Pagination**
- **Use case**: Google APIs, Facebook Graph API
- **How it works**: `GET /api/users?cursor=eyJpZCI6MTIzNDV9&limit=20`
- **Best for**: Complex data structures, microservices

## 🎯 **Key Benefits**

### **1. Paging 3-like Experience**
- **Familiar API**: Similar to Paging 3
- **Easy Migration**: Easy to migrate from Paging 3
- **Consistent Behavior**: Consistent with Paging 3 patterns

### **2. Everything Handled Internally**
- **Zero Configuration**: No configuration needed
- **Automatic Caching**: Automatic cache management
- **Automatic Loading**: Automatic data loading
- **Automatic Error Handling**: Automatic error handling

### **3. Multiple Data Sources**
- **Room Database**: Perfect for local data
- **Server API**: Perfect for remote data
- **Social Media**: Perfect for real-time data
- **Google API**: Perfect for Google services

### **4. Performance Optimized**
- **LRU Cache**: Optimal cache eviction
- **Memory Management**: Automatic memory management
- **Efficient Loading**: Efficient data loading
- **Error Recovery**: Automatic error recovery

### **5. System Design Ready**
- **Demonstrates Understanding**: Shows knowledge of pagination
- **Performance Optimization**: Shows performance awareness
- **Complex System Handling**: Shows ability to handle complex systems
- **Production Ready**: Ready for production use

## 🚀 **Quick Start**

### **For Room Database:**
```kotlin
recyclerView.setupPaginationForRoom(
    adapter = userAdapter,
    lifecycleOwner = this,
    loadFromRoom = { offset, limit -> userDao.getUsers(offset, limit) },
    getTotalCount = { userDao.getUserCount() }
)
```

### **For Server API:**
```kotlin
recyclerView.setupPaginationForServer(
    adapter = userAdapter,
    lifecycleOwner = this,
    loadFromServer = { page, size -> userApiService.getUsers(page, size) }
)
```

### **For Social Media:**
```kotlin
recyclerView.setupPaginationForSocialMedia(
    adapter = postAdapter,
    lifecycleOwner = this,
    loadFromSocialMedia = { cursor, limit -> socialMediaApiService.getFeed(cursor, limit) }
)
```

### **For Google API:**
```kotlin
recyclerView.setupPaginationForGoogleApi(
    adapter = emailAdapter,
    lifecycleOwner = this,
    loadFromGoogleApi = { cursor, limit -> gmailApiService.getMessages(cursor, limit) }
)
```

**That's it! Everything else is handled internally by the library.**

## 📝 **License**

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 **Contributing**

Contributions are welcome! Please feel free to submit a Pull Request.

## 📞 **Support**

If you have any questions or need help, please open an issue on GitHub.
