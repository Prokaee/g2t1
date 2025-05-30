import React, {
    ReactNode,
    useState,
    useEffect,
    useRef,
    useCallback,
    useMemo,
    useLayoutEffect,
    CSSProperties,
    ChangeEvent,
} from 'react';
import '../../styles/DataTable.css';

type ColumnHeader = {
    node: ReactNode;
    hideWhenSmall?: number | null;
    grow?: number;
    sortable?: boolean;
    getSortValue?: (row: ReactNode[], columnIndex: number) => string | number | boolean | Date | null | undefined;
    disableFilter?: boolean;
    center_items?: boolean;
};

interface DataTableProps {
    topLeft?: ReactNode;
    header?: ColumnHeader[];
    data?: ReactNode[][];
    filterable?: boolean;
    supportManyRows?: boolean;
}

const DataTable: React.FC<DataTableProps> = ({
                                                 topLeft = '',
                                                 header = [],
                                                 data = [],
                                                 filterable = false,
                                                 supportManyRows = false,
                                             }) => {
    const [wrapperHeight, setWrapperHeight] = useState<number>(0);
    const [wrapperWidth, setWrapperWidth] = useState<number>(0);
    const [controlHeight, setControlHeight] = useState<number>(0);
    const [headerHeight, setHeaderHeight] = useState<number>(0);
    const [filterRowHeight, setFilterRowHeight] = useState<number>(0);

    const selfRef = useRef<HTMLDivElement>(null);
    const controlRef = useRef<HTMLDivElement>(null);
    const headerRef = useRef<HTMLTableRowElement>(null);
    const filterRowRef = useRef<HTMLTableRowElement>(null);
    const tableBodyRef = useRef<HTMLTableSectionElement>(null);

    const [currentPage, setCurrentPage] = useState<number>(1);
    const [pageDefinitions, setPageDefinitions] = useState<{ startIndex: number; count: number }[]>([]);
    const [isCalculatingPages, setIsCalculatingPages] = useState<boolean>(false);
    const [calculationProgress, setCalculationProgress] = useState<{
        currentIndex: number;
        currentPageStartIndex: number;
        rowsOnCurrentCalcPage: number;
    } | null>(null);

    const [sortConfig, setSortConfig] = useState<{
        columnIndex: number;
        direction: 'asc' | 'desc';
    } | null>(null);

    const [filters, setFilters] = useState<string[]>(() => Array(header.length).fill(''));

    /**
     * Updates filter state if header length changes
     */
    useEffect(() => {
        setFilters(prevFilters => {
            const newFilters = Array(header.length).fill('');
            for (let i = 0; i < Math.min(prevFilters.length, newFilters.length); i++) {
                newFilters[i] = prevFilters[i];
            }
            return newFilters;
        });
    }, [header.length]);

    const measureDimensions = useCallback(() => {
        let changed = false;
        if (selfRef.current && selfRef.current.parentElement) {
            const newWrapperHeight = selfRef.current.parentElement.clientHeight;
            if (newWrapperHeight !== wrapperHeight) {
                setWrapperHeight(newWrapperHeight);
                changed = true;
            }

            const newWrapperWidth = selfRef.current.parentElement.clientWidth;
            if (newWrapperWidth !== wrapperWidth) {
                setWrapperWidth(newWrapperWidth);
                changed = true;
            }
        }
        if (controlRef.current) {
            const newControlHeight = controlRef.current.clientHeight;
            if (newControlHeight !== controlHeight) {
                setControlHeight(newControlHeight);
                changed = true;
            }
        }
        if (headerRef.current) {
            const newHeaderHeight = headerRef.current.clientHeight;
            if (newHeaderHeight !== headerHeight) {
                setHeaderHeight(newHeaderHeight);
                changed = true;
            }
        }

        if (filterable && filterRowRef.current) {
            const newFilterRowHeight = filterRowRef.current.clientHeight;
            if (newFilterRowHeight !== filterRowHeight) {
                setFilterRowHeight(newFilterRowHeight);
                changed = true;
            }
        } else if (!filterable && filterRowHeight !== 0) {
            setFilterRowHeight(0);
            changed = true;
        }
        return changed;
    }, [wrapperHeight, wrapperWidth, controlHeight, headerHeight, filterRowHeight, filterable]);

    /**
     * Sets up ResizeObserver to watch for layout changes
     */
    useEffect(() => {
        measureDimensions();

        const parentElement = selfRef.current?.parentElement;
        if (!parentElement) return;

        const resizeObserver = new ResizeObserver(() => {
            measureDimensions();
        });
        resizeObserver.observe(parentElement);
        if (controlRef.current) resizeObserver.observe(controlRef.current);
        if (headerRef.current) resizeObserver.observe(headerRef.current);
        if (filterable && filterRowRef.current) resizeObserver.observe(filterRowRef.current);

        return () => {
            resizeObserver.unobserve(parentElement);
            if (controlRef.current) resizeObserver.unobserve(controlRef.current);
            if (headerRef.current) resizeObserver.unobserve(headerRef.current);
            if (filterable && filterRowRef.current) resizeObserver.unobserve(filterRowRef.current);
        };
    }, [measureDimensions, filterable]);

    /**
     * Applies filters and sorting to the data
     */
    const filteredAndSortedData = useMemo(() => {
        let processedData = [...data];

        if (filterable) {
            processedData = processedData.filter(row => {
                return header.every((colConfig, colIndex) => {
                    if (colConfig.disableFilter || !filters[colIndex] || filters[colIndex].trim() === '') {
                        return true;
                    }
                    const cellValue = row[colIndex];
                    const cellText = String(cellValue ?? '').toLowerCase();
                    return cellText.includes(filters[colIndex].toLowerCase());
                });
            });
        }

        if (sortConfig && sortConfig.columnIndex !== null && header[sortConfig.columnIndex]?.sortable) {
            const {columnIndex, direction} = sortConfig;
            const columnToSort = header[columnIndex];

            processedData.sort((a, b) => {
                const valA = columnToSort.getSortValue ? columnToSort.getSortValue(a, columnIndex) : a[columnIndex];
                const valB = columnToSort.getSortValue ? columnToSort.getSortValue(b, columnIndex) : b[columnIndex];

                if (valA === null || valA === undefined) return direction === 'asc' ? -1 : 1;
                if (valB === null || valB === undefined) return direction === 'asc' ? 1 : -1;

                if (typeof valA === 'string' && typeof valB === 'string') {
                    return direction === 'asc' ? valA.localeCompare(valB) : valB.localeCompare(valA);
                }

                if (valA < valB) return direction === 'asc' ? -1 : 1;
                if (valA > valB) return direction === 'asc' ? 1 : -1;
                return 0;
            });
        }
        return processedData;
    }, [data, filters, sortConfig, header, filterable]);

    /**
     * Triggers page recalculation when filtered/sorted data or height changes
     */
    useEffect(() => {
        if (filteredAndSortedData.length === 0 || wrapperHeight === 0) {
            setPageDefinitions([]);
            setIsCalculatingPages(false);
            setCalculationProgress(null);
            setCurrentPage(1);
            return;
        }
        setPageDefinitions([]);
        setCurrentPage(1);
        setIsCalculatingPages(true);
        setCalculationProgress({
            currentIndex: 0,
            currentPageStartIndex: 0,
            rowsOnCurrentCalcPage: 0,
        });
    }, [filteredAndSortedData, wrapperHeight, controlHeight, headerHeight, filterRowHeight]);

    /**
     * Core logic to incrementally calculate how many rows fit into a page
     */
    const calcRoutine = () => {
        if (!isCalculatingPages || !calculationProgress || !tableBodyRef.current || filteredAndSortedData.length === 0) {
            if (isCalculatingPages && filteredAndSortedData.length === 0) {
                setIsCalculatingPages(false);
                setCalculationProgress(null);
                setPageDefinitions([]);
            }
            return;
        }

        const {currentIndex, currentPageStartIndex, rowsOnCurrentCalcPage} = calculationProgress;
        const availableHeight = wrapperHeight - controlHeight - headerHeight - (filterable ? filterRowHeight : 0);

        if (currentIndex >= filteredAndSortedData.length) {
            const finalPageDefs = [...pageDefinitions];
            if (rowsOnCurrentCalcPage > 0) {
                finalPageDefs.push({
                    startIndex: currentPageStartIndex,
                    count: rowsOnCurrentCalcPage,
                });
            }
            setPageDefinitions(finalPageDefs);
            setIsCalculatingPages(false);
            setCalculationProgress(null);
            return;
        }

        if (availableHeight <= 0) {
            setPageDefinitions(filteredAndSortedData.length > 0 ? filteredAndSortedData.map((_, idx) => ({
                startIndex: idx,
                count: 1
            })) : []);
            setIsCalculatingPages(false);
            setCalculationProgress(null);
            return;
        }

        const currentRenderedRowsHeight = tableBodyRef.current.scrollHeight;

        if (currentRenderedRowsHeight <= availableHeight) {
            setCalculationProgress({
                currentPageStartIndex: currentPageStartIndex,
                rowsOnCurrentCalcPage: (currentIndex - currentPageStartIndex) + 1,
                currentIndex: currentIndex + 1,
            });
        } else {
            if (rowsOnCurrentCalcPage > 0) {
                setPageDefinitions(prev => [...prev, {
                    startIndex: currentPageStartIndex,
                    count: rowsOnCurrentCalcPage,
                }]);
                setCalculationProgress({
                    currentIndex: currentIndex,
                    currentPageStartIndex: currentIndex,
                    rowsOnCurrentCalcPage: 0,
                });
            } else {
                setPageDefinitions(prev => [...prev, {
                    startIndex: currentPageStartIndex,
                    count: 1,
                }]);
                setCalculationProgress({
                    currentIndex: currentIndex + 1,
                    currentPageStartIndex: currentIndex + 1,
                    rowsOnCurrentCalcPage: 0,
                });
            }
        }
    }

    /**
     * Runs `calcRoutine` based on supportManyRows flag and useEffect / useLayoutEffect triggers
     */
    useEffect(() => {
        if (supportManyRows) {
            calcRoutine()
        }
    }, [isCalculatingPages, calculationProgress, filteredAndSortedData, wrapperHeight, controlHeight, headerHeight, filterRowHeight, pageDefinitions, filterable]);
    useLayoutEffect(() => {
        if (!supportManyRows) {
            calcRoutine()
        }
    }, [isCalculatingPages, calculationProgress, filteredAndSortedData, wrapperHeight, controlHeight, headerHeight, filterRowHeight, pageDefinitions, filterable]);

    /**
     * Computes which rows to render for the current page
     */
    const rowsToRender = useMemo(() => {
        if (isCalculatingPages && calculationProgress) {
            const {currentPageStartIndex, currentIndex} = calculationProgress;
            if (currentIndex < filteredAndSortedData.length) {
                return filteredAndSortedData.slice(currentPageStartIndex, currentIndex + 1);
            } else {
                return filteredAndSortedData.slice(currentPageStartIndex, filteredAndSortedData.length);
            }
        } else if (pageDefinitions.length > 0 && currentPage >= 1 && currentPage <= pageDefinitions.length) {
            const pageDef = pageDefinitions[currentPage - 1];
            return filteredAndSortedData.slice(pageDef.startIndex, pageDef.startIndex + pageDef.count);
        }
        return [];
    }, [isCalculatingPages, calculationProgress, filteredAndSortedData, pageDefinitions, currentPage]);

    const totalPages = pageDefinitions.length;

    const handlePrevPage = () => setCurrentPage(prev => Math.max(1, prev - 1));
    const handleNextPage = () => setCurrentPage(prev => Math.min(totalPages, prev + 1));

    /**
     * Toggles sorting when a header is clicked
     * @param columnIndex - index of the clicked column
     */
    const handleHeaderClick = (columnIndex: number) => {
        const column = header[columnIndex];
        if (!column || !column.sortable) return;
        let direction: 'asc' | 'desc' = 'asc';
        if (sortConfig && sortConfig.columnIndex === columnIndex && sortConfig.direction === 'asc') {
            direction = 'desc';
        }
        setSortConfig({columnIndex, direction});
    };

    /**
     * Updates a column's filter value
     * @param columnIndex - index of the column
     * @param event - change event from input
     */
    const handleFilterChange = (columnIndex: number, event: ChangeEvent<HTMLInputElement>) => {
        const newFilters = [...filters];
        newFilters[columnIndex] = event.target.value;
        setFilters(newFilters);
    };

    /**
     * Returns a string summary of what is currently being shown
     */
    const getShowingText = () => {
        if (isCalculatingPages) return "Calculating pages...";
        if (filteredAndSortedData.length === 0) {
            if (data.length > 0 && filters.some(f => f.trim() !== '')) return `Showing 0 of ${data.length} (filtered from ${data.length})`;
            return "Showing 0 of 0";
        }
        if (totalPages === 0 && filteredAndSortedData.length > 0) return "No items fit";
        const pageDef = pageDefinitions[currentPage - 1];
        if (!pageDef) return "Loading...";
        const startItem = pageDef.startIndex + 1;
        const endItem = pageDef.startIndex + pageDef.count;
        const totalItems = filteredAndSortedData.length;
        let suffix = "";
        if (filterable && data.length !== totalItems) {
            suffix = ` (filtered from ${data.length})`;
        }
        return `Showing ${startItem} - ${endItem} of ${totalItems}${suffix}`;
    };

    /**
     * Computes unique key for a row based on current state
     * @param rowIndexInSlice - index of the row within the slice
     */
    const getRowKey = (rowIndexInSlice: number): string | number => {
        if (isCalculatingPages && calculationProgress) {
            return `calc-${calculationProgress.currentPageStartIndex + rowIndexInSlice}`;
        }
        if (pageDefinitions.length > 0 && currentPage >= 1 && currentPage <= pageDefinitions.length) {
            const pageDef = pageDefinitions[currentPage - 1];
            if (pageDef) return `page-${pageDef.startIndex + rowIndexInSlice}`;
        }
        return `row-${rowIndexInSlice}`;
    };

    /**
     * Computes inline styles for a cell, based on responsiveness and flex grow settings
     */
    const getCellStyle = (columnConfig: ColumnHeader | undefined): CSSProperties => {
        const style: CSSProperties = {};
        if (columnConfig?.grow !== undefined) {
            style.flexGrow = columnConfig.grow;
        }

        if (columnConfig?.hideWhenSmall && wrapperWidth > 0 && wrapperWidth < columnConfig.hideWhenSmall) {
            style.display = 'none';
        }

        if (columnConfig?.center_items) {
            style.display = 'flex';
            style.flexDirection = 'row';
            style.justifyContent = 'center';
            style.alignItems = 'center';
        }
        return style;
    };

    const statusMessageCellStyle: CSSProperties = {
        flexGrow: 1,
        textAlign: 'center',
        padding: '16px 8px',
    };

    return (
        <div className="datatable-wrapper" ref={selfRef}>
            <div className="datatable-control" ref={controlRef}>
                {topLeft && <div className="datatable-control-label">{topLeft}</div>}
                <div className="datatable-control-showing">{getShowingText()}</div>
                <div className="datatable-control-change-page">
                    <button onClick={handlePrevPage} disabled={isCalculatingPages || currentPage <= 1}>◀</button>
                    <span>{isCalculatingPages ? '...' : currentPage} / {isCalculatingPages ? '...' : (totalPages > 0 ? totalPages : 1)}</span>
                    <button onClick={handleNextPage}
                            disabled={isCalculatingPages || currentPage >= totalPages || totalPages === 0}>▶
                    </button>
                </div>
            </div>
            <div>
                <table className="datatable">
                    <thead>
                    <tr ref={headerRef}>
                        {header.map((column, index) => (
                            <th
                                key={`header-${index}`}
                                style={getCellStyle(column)}
                                onClick={() => handleHeaderClick(index)}
                                className={column.sortable ? 'sortable-header' : ''}
                            >
                                {column.node}
                                {sortConfig && sortConfig.columnIndex === index && (
                                    <span className="sort-indicator">
                                            {sortConfig.direction === 'asc' ? ' ▲' : ' ▼'}
                                        </span>
                                )}
                            </th>
                        ))}
                    </tr>
                    {filterable && header.length > 0 && (
                        <tr ref={filterRowRef} className="datatable-filter-row">
                            {header.map((column, index) => (
                                <td key={`filter-${index}`} style={getCellStyle(column)}
                                    className="datatable-filter-cell">
                                    {!column.disableFilter && (
                                        <input
                                            type="text"
                                            className="datatable-filter-input"
                                            placeholder={`Filter ${typeof column.node === 'string' ? column.node : `Col ${index + 1}`}...`}
                                            value={filters[index]}
                                            onChange={(e) => handleFilterChange(index, e)}
                                            onClick={(e) => e.stopPropagation()}
                                        />
                                    )}
                                </td>
                            ))}
                        </tr>
                    )}
                    </thead>
                    <tbody ref={tableBodyRef}>
                    {rowsToRender.map((rowContent, rowIndex) => (
                        <tr key={getRowKey(rowIndex)} className="datatable-row">
                            {rowContent.map((cell, cellIndex) => (
                                <td key={cellIndex} style={getCellStyle(header[cellIndex])}>
                                    {cell}
                                </td>
                            ))}
                        </tr>
                    ))}
                    {isCalculatingPages && rowsToRender.length === 0 && calculationProgress && calculationProgress.currentIndex < filteredAndSortedData.length && (
                        <tr>
                            <td style={statusMessageCellStyle} colSpan={header.length || 1}>Calculating...</td>
                        </tr>
                    )}
                    {!isCalculatingPages && filteredAndSortedData.length > 0 && rowsToRender.length === 0 && totalPages === 0 && (
                        <tr>
                            <td style={statusMessageCellStyle} colSpan={header.length || 1}>No rows fit on the page.
                            </td>
                        </tr>
                    )}
                    {!isCalculatingPages && filteredAndSortedData.length === 0 && (
                        <tr>
                            <td style={statusMessageCellStyle} colSpan={header.length || 1}>
                                {data.length > 0 && filters.some(f => f.trim() !== '') ? 'No data matches filters.' : 'No data available.'}
                            </td>
                        </tr>
                    )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default DataTable;