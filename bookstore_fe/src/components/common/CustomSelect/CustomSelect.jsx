import {
    Children,
    Fragment,
    isValidElement,
    useCallback,
    useEffect,
    useId,
    useLayoutEffect,
    useMemo,
    useRef,
    useState,
} from "react";
import { createPortal } from "react-dom";

const collectOptions = (children, options = []) => {
    Children.forEach(children, (child) => {
        if (!isValidElement(child)) return;
        if (child.type === Fragment) {
            collectOptions(child.props.children, options);
            return;
        }
        if (child.type !== "option") return;

        const label = child.props.children;
        const value =
            child.props.value ??
            (typeof label === "string" || typeof label === "number"
                ? String(label)
                : "");
        options.push({
            key: child.key ?? `${value}-${options.length}`,
            value: String(value),
            label,
            disabled: Boolean(child.props.disabled),
        });
    });
    return options;
};

const CustomSelect = ({
    children,
    value,
    defaultValue,
    onChange,
    onBlur,
    onFocus,
    onKeyDown,
    className = "",
    style,
    id,
    name,
    form,
    required = false,
    disabled = false,
    title,
    placeholder = "",
    autoFocus = false,
    ...buttonProps
}) => {
    const generatedId = useId();
    const controlId = id || `custom-select-${generatedId}`;
    const listboxId = `${controlId}-listbox`;
    const buttonRef = useRef(null);
    const menuRef = useRef(null);
    const optionRefs = useRef([]);
    const isControlled = value !== undefined;
    const [internalValue, setInternalValue] = useState(() =>
        String(defaultValue ?? ""),
    );
    const selectedValue = String(isControlled ? value : internalValue);
    const options = useMemo(() => collectOptions(children), [children]);
    const selectedOption = options.find(
        (option) => option.value === selectedValue,
    );
    const [isOpen, setIsOpen] = useState(false);
    const [activeIndex, setActiveIndex] = useState(-1);
    const [menuPosition, setMenuPosition] = useState(null);

    const getEnabledIndex = useCallback(
        (start, direction) => {
            if (options.length === 0) return -1;
            let index = start;
            for (let count = 0; count < options.length; count += 1) {
                if (index < 0) index = options.length - 1;
                if (index >= options.length) index = 0;
                if (!options[index].disabled) return index;
                index += direction;
            }
            return -1;
        },
        [options],
    );

    const updateMenuPosition = useCallback(() => {
        const rect = buttonRef.current?.getBoundingClientRect();
        if (!rect) return;

        const estimatedHeight = Math.min(options.length * 40 + 8, 280);
        const spaceBelow = window.innerHeight - rect.bottom;
        const openAbove = spaceBelow < estimatedHeight && rect.top > spaceBelow;
        const maxHeight = Math.max(
            100,
            Math.min(280, openAbove ? rect.top - 8 : spaceBelow - 8),
        );
        const width = Math.min(rect.width, window.innerWidth - 16);
        const left = Math.max(
            8,
            Math.min(rect.left, window.innerWidth - width - 8),
        );

        setMenuPosition({
            left,
            width,
            maxHeight,
            top: openAbove
                ? Math.max(8, rect.top - Math.min(estimatedHeight, maxHeight))
                : rect.bottom + 4,
        });
    }, [options.length]);

    const openMenu = useCallback(
        (preferredIndex) => {
            if (disabled) return;
            const selectedIndex = options.findIndex(
                (option) => option.value === selectedValue,
            );
            const firstEnabled = getEnabledIndex(0, 1);
            const startIndex =
                preferredIndex !== undefined
                    ? preferredIndex
                    : selectedIndex >= 0
                      ? selectedIndex
                      : firstEnabled;
            setActiveIndex(getEnabledIndex(startIndex, 1));
            updateMenuPosition();
            setIsOpen(true);
        },
        [
            disabled,
            getEnabledIndex,
            options,
            selectedValue,
            updateMenuPosition,
        ],
    );

    const closeMenu = useCallback(() => {
        setIsOpen(false);
        setMenuPosition(null);
    }, []);

    const selectOption = useCallback(
        (option) => {
            if (!option || option.disabled) return;
            if (!isControlled) setInternalValue(option.value);
            onChange?.({
                target: { name, value: option.value },
                currentTarget: { name, value: option.value },
            });
            closeMenu();
            buttonRef.current?.focus();
        },
        [closeMenu, isControlled, onChange],
    );

    useLayoutEffect(() => {
        if (!isOpen) return undefined;
        updateMenuPosition();
        const reposition = () => updateMenuPosition();
        window.addEventListener("resize", reposition);
        window.addEventListener("scroll", reposition, true);
        return () => {
            window.removeEventListener("resize", reposition);
            window.removeEventListener("scroll", reposition, true);
        };
    }, [isOpen, updateMenuPosition]);

    useEffect(() => {
        if (!isOpen) return undefined;
        const closeOnOutsidePointer = (event) => {
            if (
                !buttonRef.current?.contains(event.target) &&
                !menuRef.current?.contains(event.target)
            ) {
                closeMenu();
            }
        };
        document.addEventListener("pointerdown", closeOnOutsidePointer);
        return () =>
            document.removeEventListener("pointerdown", closeOnOutsidePointer);
    }, [closeMenu, isOpen]);

    useEffect(() => {
        if (isOpen && activeIndex >= 0) {
            optionRefs.current[activeIndex]?.scrollIntoView({
                block: "nearest",
            });
        }
    }, [activeIndex, isOpen]);

    useEffect(() => {
        if (autoFocus) buttonRef.current?.focus();
    }, [autoFocus]);

    const handleKeyDown = (event) => {
        onKeyDown?.(event);
        if (event.defaultPrevented) return;

        if (event.key === "ArrowDown" || event.key === "ArrowUp") {
            event.preventDefault();
            const direction = event.key === "ArrowDown" ? 1 : -1;
            if (!isOpen) {
                openMenu();
                return;
            }
            setActiveIndex((current) =>
                getEnabledIndex(
                    current < 0 ? 0 : current + direction,
                    direction,
                ),
            );
        } else if (event.key === "Home" && isOpen) {
            event.preventDefault();
            setActiveIndex(getEnabledIndex(0, 1));
        } else if (event.key === "End" && isOpen) {
            event.preventDefault();
            setActiveIndex(getEnabledIndex(options.length - 1, -1));
        } else if (
            (event.key === "Enter" || event.key === " ") &&
            isOpen
        ) {
            event.preventDefault();
            selectOption(options[activeIndex]);
        } else if (event.key === "Escape" && isOpen) {
            event.preventDefault();
            closeMenu();
        } else if (event.key === "Tab" && isOpen) {
            closeMenu();
        }
    };

    return (
        <>
            <button
                {...buttonProps}
                ref={buttonRef}
                id={controlId}
                type="button"
                className={`custom-select-trigger ${className}`.trim()}
                style={style}
                title={title}
                disabled={disabled}
                role="combobox"
                aria-haspopup="listbox"
                aria-expanded={isOpen}
                aria-controls={listboxId}
                aria-activedescendant={
                    isOpen && activeIndex >= 0
                        ? `${listboxId}-option-${activeIndex}`
                        : undefined
                }
                aria-required={required || undefined}
                onClick={() => (isOpen ? closeMenu() : openMenu())}
                onKeyDown={handleKeyDown}
                onBlur={onBlur}
                onFocus={onFocus}
            >
                <span className="custom-select-value">
                    {selectedOption?.label ?? placeholder}
                </span>
            </button>

            <select
                className="custom-select-native"
                aria-hidden="true"
                tabIndex={-1}
                name={name}
                form={form}
                required={required}
                disabled={disabled}
                value={selectedValue}
                onChange={() => {}}
                onInvalid={(event) => {
                    event.preventDefault();
                    buttonRef.current?.focus();
                }}
            >
                {options.map((option) => (
                    <option
                        key={option.key}
                        value={option.value}
                        disabled={option.disabled}
                    >
                        {option.label}
                    </option>
                ))}
            </select>

            {isOpen &&
                menuPosition &&
                createPortal(
                    <div
                        ref={menuRef}
                        id={listboxId}
                        className="custom-select-menu"
                        role="listbox"
                        aria-label={
                            buttonProps["aria-label"] || title || undefined
                        }
                        style={menuPosition}
                    >
                        {options.map((option, index) => (
                            <button
                                key={option.key}
                                ref={(element) => {
                                    optionRefs.current[index] = element;
                                }}
                                id={`${listboxId}-option-${index}`}
                                type="button"
                                role="option"
                                aria-selected={option.value === selectedValue}
                                disabled={option.disabled}
                                className={`custom-select-option ${
                                    option.value === selectedValue
                                        ? "selected"
                                        : ""
                                } ${index === activeIndex ? "active" : ""}`}
                                onMouseDown={(event) =>
                                    event.preventDefault()
                                }
                                onMouseEnter={() => setActiveIndex(index)}
                                onClick={() => selectOption(option)}
                            >
                                {option.label}
                            </button>
                        ))}
                    </div>,
                    document.body,
                )}
        </>
    );
};

export default CustomSelect;
