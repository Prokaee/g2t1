import React, {
    ReactNode,
    useState,
    useEffect,
    useRef,
    useCallback,
    useMemo,
    useLayoutEffect,
} from 'react';
import '../../styles/DataTable.css';

type ColumnHeader = { node: ReactNode; hideWhenSmall?: number | null };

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
                                                 filterable = false,
                                             }) => {
    type SortConfig = { column: number; direction: 'asc' | 'desc' } | null;
    const [sortConfig, setSortConfig] = useState<SortConfig>(null);

    const numHeaderCols = header.length;
    const numCols = numHeaderCols > 0 ? numHeaderCols : data[0]?.length || 0;
    const [filters, setFilters] = useState<string[]>(() => Array(numCols).fill(''));

    useEffect(() => setFilters(Array(numCols).fill('')), [numCols]);

    const filteredData = useMemo(() => {
        if (!filterable || filters.every(f => f === '')) return data;
        return data.filter(row =>
            filters.every((f, idx) => {
                if (!f) return true;
                const cell = String(row[idx] ?? '').toLowerCase();
                return cell.includes(f.toLowerCase());
            })
        );
    }, [data, filters, filterable]);

    const sortedData = useMemo(() => {
        if (!sortConfig) return filteredData;
        const {column, direction} = sortConfig;
        return [...filteredData].sort((a, b) => {
            const aStr = String(a[column]);
            const bStr = String(b[column]);
            if (aStr < bStr) return direction === 'asc' ? -1 : 1;
            if (aStr > bStr) return direction === 'asc' ? 1 : -1;
            return 0;
        });
    }, [filteredData, sortConfig]);

    const [rowsPerPage, setRowsPerPage] = useState(0);
    const [currentPage, setCurrentPage] = useState(1);
    const [numEmptyRows, setNumEmptyRows] = useState(0);
    const [rowHeight, setRowHeight] = useState<number>(0);
    const [vw, setVw] = useState<number>(() => window.innerWidth);

    const wrapperRef = useRef<HTMLDivElement>(null);
    const tableRef = useRef<HTMLTableElement>(null);
    const headerRef = useRef<HTMLTableSectionElement>(null);
    const firstDataRowRef = useRef<HTMLTableRowElement>(null);

    const numDataRows = sortedData.length;

    const measure = useCallback(() => {
        if (!wrapperRef.current || !headerRef.current || !firstDataRowRef.current) return;

        const wrapperH = wrapperRef.current.clientHeight;
        const headerH = headerRef.current.offsetHeight;
        const rowH = firstDataRowRef.current.offsetHeight;
        const availH = wrapperH - headerH;

        if (rowH === 0 || availH <= 0) {
            requestAnimationFrame(measure);
            return;
        }
        setRowHeight(rowH);
        const capacity = Math.max(0, Math.floor(availH / rowH) - 1);
        setRowsPerPage(capacity);
    }, []);

    useLayoutEffect(measure, [measure, header.length, data.length, filterable]);

    useEffect(() => {
        if (!wrapperRef.current) return;
        const ro = new ResizeObserver(measure);
        ro.observe(wrapperRef.current);
        return () => ro.disconnect();
    }, [measure]);

    useEffect(() => {
        const onResize = () => setVw(window.innerWidth);
        window.addEventListener('resize', onResize);
        return () => window.removeEventListener('resize', onResize);
    }, []);

    useEffect(() => {
        if (rowsPerPage <= 0) {
            setNumEmptyRows(0);
            setCurrentPage(1);
            return;
        }
        const totalPages = Math.max(1, Math.ceil(numDataRows / rowsPerPage));
        setCurrentPage(p => (p > totalPages ? totalPages : p));
        const startIdx = (currentPage - 1) * rowsPerPage;
        const realCount = Math.min(rowsPerPage, numDataRows - startIdx);
        setNumEmptyRows(rowsPerPage - realCount);
    }, [rowsPerPage, numDataRows, currentPage]);

    const totalPages = rowsPerPage > 0 ? Math.ceil(numDataRows / rowsPerPage) : 1;
    const startIndex = (currentPage - 1) * rowsPerPage;
    const visibleRows =
        rowsPerPage > 0
            ? sortedData.slice(startIndex, startIndex + rowsPerPage)
            : sortedData;

    const colSmall: (number | null)[] = useMemo(() => {
        if (header.length > 0) return header.map(h => h.hideWhenSmall ?? null);
        return Array(numCols).fill(null);
    }, [header, numCols]);

    const hide = (idx: number) => {
        const bp = colSmall[idx];
        return bp != null && vw < bp;
    };

    const emptyRows = Array.from({length: numEmptyRows}, (_, i) => (
        <tr
            key={`empty-${i}`}
            className="datatable-empty-row"
            style={rowHeight > 0 ? {height: `${rowHeight}px`} : undefined}
        >
            {Array.from({length: numCols}).map((_, ci) => (
                <td key={`empty-${i}-${ci}`} style={hide(ci) ? {display: 'none'} : undefined}></td>
            ))}
        </tr>
    ));

    const handleSort = (colIndex: number) => {
        setSortConfig(prev => {
            if (prev?.column === colIndex) {
                const nextDir = prev.direction === 'asc' ? 'desc' : 'asc';
                return {column: colIndex, direction: nextDir};
            }
            return {column: colIndex, direction: 'asc'};
        });
        setCurrentPage(1);
    };

    const handleFilterChange = (colIndex: number, value: string) => {
        setFilters(prev => {
            const next = [...prev];
            next[colIndex] = value;
            return next;
        });
        setCurrentPage(1);
    };

    return (
        <div className="datatable-wrapper" ref={wrapperRef}>
            <div className="datatable-control">
                {topLeft && <div className="datatable-control-label">{topLeft}</div>}
                <div className="datatable-control-showing">
                    {numDataRows > 0
                        ? `Showing ${startIndex + 1}-${startIndex + visibleRows.length} of ${numDataRows}`
                        : 'Showing 0 of 0'}
                </div>
                <div className="datatable-control-change-page">
                    <button onClick={() => setCurrentPage(p => Math.max(p - 1, 1))} disabled={currentPage <= 1}>
                        ◀
                    </button>
                    <span>{currentPage} / {totalPages}</span>
                    <button onClick={() => setCurrentPage(p => Math.min(p + 1, totalPages))}
                            disabled={currentPage >= totalPages}>
                        ▶
                    </button>
                </div>
            </div>

            <table className="datatable" ref={tableRef}>
                {header.length > 0 && (
                    <thead ref={headerRef}>
                    <tr>
                        {header.map((col, idx) => {
                            const isSorted = sortConfig?.column === idx;
                            const arrow = isSorted
                                ? sortConfig!.direction === 'asc' ? ' ▲' : ' ▼'
                                : '';
                            return (
                                <th
                                    key={idx}
                                    onClick={() => handleSort(idx)}
                                    style={{
                                        cursor: 'pointer',
                                        userSelect: 'none',
                                        display: hide(idx) ? 'none' : undefined
                                    }}
                                >
                                    {col.node}{arrow}
                                </th>
                            );
                        })}
                    </tr>

                    {filterable && (
                        <tr className="datatable-filter-row">
                            {Array.from({length: numCols}).map((_, idx) => (
                                <th key={`filter-${idx}`} style={hide(idx) ? {display: 'none'} : undefined}>
                                    <input
                                        type="text"
                                        value={filters[idx] ?? ''}
                                        onChange={e => handleFilterChange(idx, e.target.value)}
                                        className="datatable-filter-input"
                                    />
                                </th>
                            ))}
                        </tr>
                    )}
                    </thead>
                )}

                <tbody>
                {visibleRows.map((row, rowIndex) => (
                    <tr key={startIndex + rowIndex} ref={rowIndex === 0 ? firstDataRowRef : null}>
                        {row.map((cell, cellIndex) => <td key={cellIndex} style={hide(cellIndex) ? {display: 'none'} : undefined}>{cell}</td>)}
                    </tr>
                ))}
                {emptyRows}
                </tbody>
            </table>
        </div>
    );
};

export default DataTable;
