AS := as

AR := ar
ARFLAGS := crs

SRC_DIR   := ./src
BUILD_DIR := ./build

SRC := $(wildcard $(SRC_DIR)/*.s)
OBJ := $(patsubst $(SRC_DIR)/%.s, $(BUILD_DIR)/%.o, $(SRC))
LIB := e2lib.a

all: $(LIB)

clean:
	rm -rfv $(LIB) $(BUILD_DIR)

$(LIB): $(OBJ)
	$(AR) $(ARFLAGS) $@ $^

$(BUILD_DIR)/%.o: $(SRC_DIR)/%.s | $(BUILD_DIR)
	$(AS) -o $@ -c $<

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

.PHONY: all clean
