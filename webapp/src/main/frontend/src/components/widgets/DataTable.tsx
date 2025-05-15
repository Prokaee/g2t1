import React, {
    ReactNode,
    useState,
    useEffect,
    useRef,
    useCallback,
    useMemo,
    useLayoutEffect,
    CSSProperties,
} from 'react';
import '../../styles/DataTable.css';

type ColumnHeader = {
    node: ReactNode;
    hideWhenSmall?: number | null;
    grow?: number;
};

interface DataTableProps {
    topLeft?: ReactNode;
    header?: ColumnHeader[];
    data?: ReactNode[][];
    filterable?: boolean;
}

const DataTable: React.FC<DataTableProps> = ({
                                                 topLeft = '',
                                                 header = [],
                                                 data = [],
                                             }) => {
    const [wrapperHeight, setWrapperHeight] = useState<number>(0);
    const [controlHeight, setControlHeight] = useState<number>(0);
    const [headerHeight, setHeaderHeight] = useState<number>(0);

    const selfRef = useRef<HTMLDivElement>(null);
    const controlRef = useRef<HTMLDivElement>(null);
    const headerRef = useRef<HTMLTableRowElement>(null);
    const tableBodyRef = useRef<HTMLTableSectionElement>(null);

    const [currentPage, setCurrentPage] = useState<number>(1);
    const [pageDefinitions, setPageDefinitions] = useState<{ startIndex: number; count: number }[]>([]);
    const [isCalculatingPages, setIsCalculatingPages] = useState<boolean>(false);
    const [calculationProgress, setCalculationProgress] = useState<{
        currentIndex: number;
        currentPageStartIndex: number;
        rowsOnCurrentCalcPage: number;
    } | null>(null);

    const measureHeights = useCallback(() => {
        let changed = false;
        if (selfRef.current && selfRef.current.parentElement) {
            const newWrapperHeight = selfRef.current.parentElement.clientHeight;
            if (newWrapperHeight !== wrapperHeight) {
                setWrapperHeight(newWrapperHeight);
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
        return changed;
    }, [wrapperHeight, controlHeight, headerHeight]);

    useEffect(() => {
        measureHeights();

        const parentElement = selfRef.current?.parentElement;
        if (!parentElement) return;

        const resizeObserver = new ResizeObserver(() => {
            measureHeights();
        });
        resizeObserver.observe(parentElement);
        if (controlRef.current) resizeObserver.observe(controlRef.current);
        if (headerRef.current) resizeObserver.observe(headerRef.current);

        return () => {
            resizeObserver.unobserve(parentElement);
            if (controlRef.current) resizeObserver.unobserve(controlRef.current);
            if (headerRef.current) resizeObserver.unobserve(headerRef.current);
        };
    }, [measureHeights]);

    useEffect(() => {
        if (data.length === 0 || wrapperHeight === 0 ) {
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
    }, [data, wrapperHeight, controlHeight, headerHeight]);

    useLayoutEffect(() => {
        if (!isCalculatingPages || !calculationProgress || !tableBodyRef.current || data.length === 0) {
            if (isCalculatingPages && data.length === 0) {
                setIsCalculatingPages(false);
                setCalculationProgress(null);
                setPageDefinitions([]);
            }
            return;
        }

        const { currentIndex, currentPageStartIndex, rowsOnCurrentCalcPage } = calculationProgress;
        const availableHeight = wrapperHeight - controlHeight - headerHeight;

        if (currentIndex >= data.length) {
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
            setPageDefinitions(data.length > 0 ? data.map((_, idx) => ({ startIndex: idx, count: 1 })) : []);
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
    }, [isCalculatingPages, calculationProgress, data, wrapperHeight, controlHeight, headerHeight, pageDefinitions]);

    const rowsToRender = useMemo(() => {
        if (isCalculatingPages && calculationProgress) {
            const { currentPageStartIndex, currentIndex } = calculationProgress;
            if (currentIndex < data.length) {
                return data.slice(currentPageStartIndex, currentIndex + 1);
            } else {
                return data.slice(currentPageStartIndex, data.length);
            }
        } else if (pageDefinitions.length > 0 && currentPage >= 1 && currentPage <= pageDefinitions.length) {
            const pageDef = pageDefinitions[currentPage - 1];
            return data.slice(pageDef.startIndex, pageDef.startIndex + pageDef.count);
        }
        return [];
    }, [isCalculatingPages, calculationProgress, data, pageDefinitions, currentPage]);

    const totalPages = pageDefinitions.length;

    const handlePrevPage = () => setCurrentPage(prev => Math.max(1, prev - 1));
    const handleNextPage = () => setCurrentPage(prev => Math.min(totalPages, prev + 1));

    const getShowingText = () => {
        if (isCalculatingPages) return "Calculating pages...";
        if (data.length === 0) return "Showing 0 of 0";
        if (totalPages === 0 && data.length > 0) return "No items fit";
        if (totalPages === 0) return "Showing 0 of 0";
        const pageDef = pageDefinitions[currentPage - 1];
        if (!pageDef) return "Loading...";
        const startItem = pageDef.startIndex + 1;
        const endItem = pageDef.startIndex + pageDef.count;
        return `Showing ${startItem} - ${endItem} of ${data.length}`;
    };

    const getRowKey = (rowIndexInSlice: number): string | number => {
        if (isCalculatingPages && calculationProgress) {
            return `calc-${calculationProgress.currentPageStartIndex + rowIndexInSlice}`;
        }
        if (pageDefinitions.length > 0 && currentPage >= 1 && currentPage <= pageDefinitions.length) {
            const pageDef = pageDefinitions[currentPage - 1];
            if(pageDef) return `page-${pageDef.startIndex + rowIndexInSlice}`;
        }
        return `row-${rowIndexInSlice}`;
    };

    const getCellStyle = (columnConfig: ColumnHeader | undefined): CSSProperties => {
        const style: CSSProperties = {

        };
        if (columnConfig?.grow !== undefined) {
            style.flexGrow = columnConfig.grow;
        }
        if (columnConfig?.hideWhenSmall && wrapperHeight < columnConfig.hideWhenSmall) {
            style.display = 'none';
        }
        return style;
    };

    const statusMessageCellStyle: CSSProperties = {
        flexGrow: 1,

    };

    return (
        <div className="datatable-wrapper" ref={selfRef}>
            <div className="datatable-control" ref={controlRef}>
                {topLeft && <div className="datatable-control-label">{topLeft}</div>}
                <div className="datatable-control-showing">{getShowingText()}</div>
                <div className="datatable-control-change-page">
                    <button onClick={handlePrevPage} disabled={isCalculatingPages || currentPage <= 1}>◀</button>
                    <span>{isCalculatingPages ? '...' : currentPage} / {isCalculatingPages ? '...' : (totalPages > 0 ? totalPages : 1) }</span>
                    <button onClick={handleNextPage} disabled={isCalculatingPages || currentPage >= totalPages || totalPages === 0}>▶</button>
                </div>
            </div>
            <div>
                <table className="datatable">
                    <thead>
                    <tr ref={headerRef}>
                        {header.map((column, index) => (
                            <th key={index} style={getCellStyle(column)}>
                                {column.node}
                            </th>
                        ))}
                    </tr>
                    </thead>
                    <tbody ref={tableBodyRef}>
                    {rowsToRender.map((rowContent, rowIndex) => (
                        <tr key={getRowKey(rowIndex)} className="datatable-row">
                            {rowContent.map((cell, cellIndex) => (
                                <td key={cellIndex} style={getCellStyle(header[cellIndex])}>
                                    {cell}
                                </td>
                            ))}
                            {}
                        </tr>
                    ))}
                    {}
                    {isCalculatingPages && rowsToRender.length === 0 && calculationProgress && calculationProgress.currentIndex < data.length && (
                        <tr><td style={statusMessageCellStyle}>Calculating...</td></tr>
                    )}
                    {!isCalculatingPages && data.length > 0 && rowsToRender.length === 0 && totalPages === 0 && (
                        <tr><td style={statusMessageCellStyle}>No rows fit on the page. Consider increasing height or reducing content per row.</td></tr>
                    )}
                    {!isCalculatingPages && data.length === 0 && (
                        <tr><td style={statusMessageCellStyle}>No data available.</td></tr>
                    )}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default DataTable;